package com.paytrixia.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.paytrixia.backend.exception.ApiException;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ScenarioService {
    private static final String DEFAULT_COMPANY_ID = "company-1";
    private static final String DEFAULT_USER_ID = "user-1";
    private static final String SCENARIOS_COLLECTION = "scenarios";
    private static final String SCENARIO_RESULTS_COLLECTION = "scenario_results";
    private static final String PAYROLL_RULES_COLLECTION = "payroll_rules";

    private final MongoTemplate mongoTemplate;
    private final ObjectMapper mapper;

    public ScenarioService(MongoTemplate mongoTemplate, ObjectMapper mapper) {
        this.mongoTemplate = mongoTemplate;
        this.mapper = mapper;
    }

    public ObjectNode createScenario(Map<String, Object> payload) {
        require(payload, "name");
        ObjectNode node = mapper.convertValue(payload, ObjectNode.class);
        String id = new ObjectId().toHexString();
        node.put("_id", id);
        node.put("companyId", DEFAULT_COMPANY_ID);
        if (!node.hasNonNull("status")) {
            node.put("status", "draft");
        }
        if (!node.hasNonNull("scenarioVersion")) {
            node.put("scenarioVersion", 1);
        }
        node.put("createdBy", DEFAULT_USER_ID);
        stampCreate(node);
        mongoTemplate.save(toDocument(node), SCENARIOS_COLLECTION);
        return node.deepCopy();
    }

    public ObjectNode listScenarios(String employeeId, String status) {
        Query query = new Query();
        query.addCriteria(Criteria.where("companyId").is(DEFAULT_COMPANY_ID));
        if (employeeId != null && !employeeId.isBlank()) {
            query.addCriteria(Criteria.where("employeeId").is(employeeId));
        }
        if (status != null && !status.isBlank()) {
            query.addCriteria(Criteria.where("status").is(status));
        }
        query.with(Sort.by(Sort.Direction.DESC, "updatedAt"));

        List<Document> docs = mongoTemplate.find(query, Document.class, SCENARIOS_COLLECTION);
        ArrayNode items = mapper.createArrayNode();
        docs.stream()
                .map(this::toObjectNode)
                .forEach(items::add);
        ObjectNode result = mapper.createObjectNode();
        result.set("items", items);
        result.put("total", items.size());
        return result;
    }

    public ObjectNode getScenario(String scenarioId) {
        return findScenario(scenarioId).deepCopy();
    }

    public ObjectNode updateScenario(String scenarioId, Map<String, Object> payload) {
        ObjectNode scenario = findScenario(scenarioId);
        payload.forEach((k, v) -> scenario.set(k, mapper.valueToTree(v)));
        scenario.put("scenarioVersion", scenario.path("scenarioVersion").asInt(1) + 1);
        stampUpdate(scenario);
        mongoTemplate.save(toDocument(scenario), SCENARIOS_COLLECTION);
        return scenario.deepCopy();
    }

    public ObjectNode runScenario(String scenarioId) {
        ObjectNode scenario = findScenario(scenarioId);
        JsonNode input = scenario.path("input");
        JsonNode components = input.path("components");
        double grossMonthly = sumNumbers(components);
        double basic = components.path("basic").asDouble(0d);
        double pfEmployee = Math.round(Math.min(basic, 15000d) * 0.12d);
        double pt = derivePt(grossMonthly);
        double tds = Math.round(Math.max(grossMonthly - pfEmployee - pt, 0) * 0.12d);
        double netMonthly = grossMonthly - pfEmployee - pt - tds;
        double annualCtc = grossMonthly * 12;

        String resultId = new ObjectId().toHexString();
        ObjectNode result = mapper.createObjectNode();
        result.put("_id", resultId);
        result.put("companyId", DEFAULT_COMPANY_ID);
        result.put("scenarioId", scenarioId);
        result.put("runId", UUID.randomUUID().toString());

        ObjectNode resultBody = mapper.createObjectNode();
        resultBody.put("grossMonthly", grossMonthly);
        ObjectNode deductions = mapper.createObjectNode();
        deductions.put("pfEmployee", pfEmployee);
        deductions.put("pt", pt);
        deductions.put("tds", tds);
        resultBody.set("deductions", deductions);
        resultBody.put("netMonthly", netMonthly);
        resultBody.put("annualCostToCompany", annualCtc);
        result.set("result", resultBody);

        ObjectNode meta = mapper.createObjectNode();
        meta.set("ruleVersionSnapshot", activeRuleSnapshot());
        meta.put("calculatedAt", Instant.now().toString());
        meta.put("scenarioVersion", scenario.path("scenarioVersion").asInt(1));
        result.set("calculationMeta", meta);
        result.put("createdAt", Instant.now().toString());

        mongoTemplate.save(toDocument(result), SCENARIO_RESULTS_COLLECTION);
        return result.deepCopy();
    }

    public ObjectNode getResults(String scenarioId, boolean latest) {
        findScenario(scenarioId);
        Query query = new Query();
        query.addCriteria(Criteria.where("companyId").is(DEFAULT_COMPANY_ID));
        query.addCriteria(Criteria.where("scenarioId").is(scenarioId));
        query.with(Sort.by(Sort.Direction.DESC, "createdAt"));
        List<ObjectNode> results = mongoTemplate.find(query, Document.class, SCENARIO_RESULTS_COLLECTION)
                .stream()
                .map(this::toObjectNode)
                .toList();

        ObjectNode response = mapper.createObjectNode();
        if (latest) {
            response.set("item", results.isEmpty() ? NullNode.getInstance() : results.get(0).deepCopy());
        } else {
            ArrayNode items = mapper.createArrayNode();
            results.forEach(r -> items.add(r.deepCopy()));
            response.set("items", items);
        }
        response.put("total", results.size());
        return response;
    }

    public ObjectNode cloneScenario(String scenarioId) {
        ObjectNode source = findScenario(scenarioId);
        ObjectNode clone = source.deepCopy();
        String cloneId = new ObjectId().toHexString();
        clone.put("_id", cloneId);
        clone.put("name", source.path("name").asText() + "-clone");
        clone.put("status", "draft");
        clone.put("scenarioVersion", 1);
        stampCreate(clone);
        mongoTemplate.save(toDocument(clone), SCENARIOS_COLLECTION);
        return clone.deepCopy();
    }

    private ObjectNode findScenario(String scenarioId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("_id").is(scenarioId));
        query.addCriteria(Criteria.where("companyId").is(DEFAULT_COMPANY_ID));
        Document node = mongoTemplate.findOne(query, Document.class, SCENARIOS_COLLECTION);
        if (node == null) {
            throw new ApiException("Scenario not found", "NOT_FOUND", HttpStatus.NOT_FOUND.value());
        }
        return toObjectNode(node);
    }

    private ObjectNode activeRuleSnapshot() {
        ObjectNode snapshot = mapper.createObjectNode();
        Query query = new Query();
        query.addCriteria(Criteria.where("companyId").is(DEFAULT_COMPANY_ID));
        query.addCriteria(Criteria.where("status").is("active"));
        List<Document> docs = mongoTemplate.find(query, Document.class, PAYROLL_RULES_COLLECTION);
        docs.stream()
                .map(this::toObjectNode)
                .forEach(r -> snapshot.put(r.path("ruleType").asText().toLowerCase(), r.path("version").asInt()));
        return snapshot;
    }

    private double derivePt(double grossMonthly) {
        Query query = new Query();
        query.addCriteria(Criteria.where("companyId").is(DEFAULT_COMPANY_ID));
        query.addCriteria(Criteria.where("ruleType").is("PT"));
        query.addCriteria(Criteria.where("status").is("active"));
        query.with(Sort.by(Sort.Direction.DESC, "version"));
        query.limit(1);
        Document activePtRuleDoc = mongoTemplate.findOne(query, Document.class, PAYROLL_RULES_COLLECTION);
        ObjectNode activePtRule = activePtRuleDoc == null ? null : toObjectNode(activePtRuleDoc);
        if (activePtRule == null) {
            return grossMonthly >= 15000 ? 200d : 0d;
        }
        JsonNode slabs = activePtRule.path("definition").path("slabs");
        if (!slabs.isArray()) {
            return 0d;
        }
        for (JsonNode slab : slabs) {
            double min = slab.path("min").asDouble(0d);
            double max = slab.path("max").asDouble(Double.MAX_VALUE);
            if (grossMonthly >= min && grossMonthly <= max) {
                return slab.path("tax").asDouble(0d);
            }
        }
        return 0d;
    }

    private double sumNumbers(JsonNode node) {
        if (node == null || !node.isObject()) {
            return 0d;
        }
        double sum = 0d;
        var fields = node.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> next = fields.next();
            if (next.getValue().isNumber()) {
                sum += next.getValue().asDouble();
            }
        }
        return sum;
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
