package com.paytrixia.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.paytrixia.backend.exception.ApiException;
import org.bson.Document;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.bson.types.ObjectId;

@Service
public class EmployeeService {
    private static final String EMPLOYEES_COLLECTION = "employees";
    private static final String SALARY_STRUCTURES_COLLECTION = "employee_salary_structures";
    private static final String DEFAULT_COMPANY_ID = "company-1";

    private final MongoTemplate mongoTemplate;
    private final ObjectMapper mapper;

    public EmployeeService(MongoTemplate mongoTemplate, ObjectMapper mapper) {
        this.mongoTemplate = mongoTemplate;
        this.mapper = mapper;
    }

    public ObjectNode listEmployees(String search, int page, int limit) {
        int safePage = Math.max(page, 1);
        int safeLimit = Math.max(limit, 1);

        Query query = new Query();
        query.addCriteria(Criteria.where("companyId").is(DEFAULT_COMPANY_ID));

        if (search != null && !search.isBlank()) {
            String escaped = Pattern.quote(search.trim());
            Criteria textCriteria = new Criteria().orOperator(
                    Criteria.where("fullName").regex(escaped, "i"),
                    Criteria.where("email").regex(escaped, "i"),
                    Criteria.where("employeeCode").regex(escaped, "i")
            );
            query.addCriteria(textCriteria);
        }

        long total = mongoTemplate.count(query, EMPLOYEES_COLLECTION);

        query.with(Sort.by(Sort.Direction.DESC, "updatedAt"));
        query.skip((long) (safePage - 1) * safeLimit);
        query.limit(safeLimit);

        List<Document> docs = mongoTemplate.find(query, Document.class, EMPLOYEES_COLLECTION);
        ArrayNode rows = mapper.createArrayNode();
        docs.stream()
                .map(this::toObjectNode)
                .forEach(rows::add);

        ObjectNode result = mapper.createObjectNode();
        result.set("items", rows);
        result.put("page", safePage);
        result.put("limit", safeLimit);
        result.put("total", total);
        return result;
    }

    public ObjectNode createEmployee(Map<String, Object> payload) {
        require(payload, "employeeCode");
        require(payload, "fullName");
        require(payload, "email");

        String employeeCode = String.valueOf(payload.get("employeeCode"));
        Query duplicateQuery = new Query();
        duplicateQuery.addCriteria(Criteria.where("companyId").is(DEFAULT_COMPANY_ID));
        duplicateQuery.addCriteria(Criteria.where("employeeCode").is(employeeCode));
        if (mongoTemplate.exists(duplicateQuery, EMPLOYEES_COLLECTION)) {
            throw new ApiException(
                    "Validation failed",
                    "VALIDATION_ERROR",
                    HttpStatus.BAD_REQUEST.value(),
                    List.of(Map.of("field", "employeeCode", "reason", "duplicate"))
            );
        }

        String id = new ObjectId().toHexString();
        ObjectNode employee = mapper.convertValue(payload, ObjectNode.class);
        employee.put("_id", id);
        employee.put("companyId", DEFAULT_COMPANY_ID);
        if (!employee.hasNonNull("status")) {
            employee.put("status", "active");
        }
        stampCreate(employee);
        mongoTemplate.save(toDocument(employee), EMPLOYEES_COLLECTION);
        return employee.deepCopy();
    }

    public ObjectNode getEmployee(String employeeId) {
        return findEmployee(employeeId).deepCopy();
    }

    public ObjectNode updateEmployee(String employeeId, Map<String, Object> payload) {
        ObjectNode employee = findEmployee(employeeId);
        payload.forEach((k, v) -> employee.set(k, mapper.valueToTree(v)));
        stampUpdate(employee);
        mongoTemplate.save(toDocument(employee), EMPLOYEES_COLLECTION);
        return employee.deepCopy();
    }

    public ArrayNode getSalaryStructures(String employeeId) {
        ensureEmployeeExists(employeeId);
        ArrayNode result = mapper.createArrayNode();
        Query query = new Query();
        query.addCriteria(Criteria.where("companyId").is(DEFAULT_COMPANY_ID));
        query.addCriteria(Criteria.where("employeeId").is(employeeId));
        query.with(Sort.by(Sort.Direction.DESC, "version"));
        List<Document> docs = mongoTemplate.find(query, Document.class, SALARY_STRUCTURES_COLLECTION);
        docs.stream()
                .map(this::toObjectNode)
                .forEach(result::add);
        return result;
    }

    public ObjectNode createSalaryStructure(String employeeId, Map<String, Object> payload) {
        ensureEmployeeExists(employeeId);
        ObjectNode struct = mapper.convertValue(payload, ObjectNode.class);
        String id = new ObjectId().toHexString();

        Query latestVersionQuery = new Query();
        latestVersionQuery.addCriteria(Criteria.where("companyId").is(DEFAULT_COMPANY_ID));
        latestVersionQuery.addCriteria(Criteria.where("employeeId").is(employeeId));
        latestVersionQuery.with(Sort.by(Sort.Direction.DESC, "version"));
        latestVersionQuery.limit(1);

        Document latest = mongoTemplate.findOne(latestVersionQuery, Document.class, SALARY_STRUCTURES_COLLECTION);
        int nextVersion = latest == null ? 1 : toObjectNode(latest).path("version").asInt(0) + 1;

        struct.put("_id", id);
        struct.put("companyId", DEFAULT_COMPANY_ID);
        struct.put("employeeId", employeeId);
        struct.put("version", nextVersion);
        if (!struct.has("isActive")) {
            struct.put("isActive", true);
        }
        stampCreate(struct);
        mongoTemplate.save(toDocument(struct), SALARY_STRUCTURES_COLLECTION);
        return struct.deepCopy();
    }

    private ObjectNode findEmployee(String employeeId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("_id").is(employeeId));
        query.addCriteria(Criteria.where("companyId").is(DEFAULT_COMPANY_ID));
        Document employee = mongoTemplate.findOne(query, Document.class, EMPLOYEES_COLLECTION);
        if (employee == null) {
            throw new ApiException("Employee not found", "NOT_FOUND", HttpStatus.NOT_FOUND.value());
        }
        return toObjectNode(employee);
    }

    private void ensureEmployeeExists(String employeeId) {
        findEmployee(employeeId);
    }

    private void require(Map<String, Object> payload, String field) {
        Object value = payload.get(field);
        if (value == null || value.toString().isBlank()) {
            throw new ApiException(
                    "Validation failed",
                    "VALIDATION_ERROR",
                    HttpStatus.BAD_REQUEST.value(),
                    List.of(Map.of("field", field, "reason", "required"))
            );
        }
    }

    private void stampCreate(ObjectNode node) {
        String now = Instant.now().toString();
        node.put("createdAt", now);
        node.put("updatedAt", now);
    }

    private void stampUpdate(ObjectNode node) {
        node.put("updatedAt", Instant.now().toString());
    }

    private ObjectNode toObjectNode(Document document) {
        return mapper.convertValue(document, ObjectNode.class);
    }

    private Document toDocument(ObjectNode node) {
        return mapper.convertValue(node, Document.class);
    }
}
