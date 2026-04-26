package com.paytrixia.backend.config;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.CompoundIndexDefinition;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexDefinition;
import org.springframework.stereotype.Component;

@Component
public class MongoSchemaInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(MongoSchemaInitializer.class);
    private final MongoTemplate mongoTemplate;

    public MongoSchemaInitializer(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            setupCompanies();
            setupUsers();
            setupEmployees();
            setupEmployeeSalaryStructures();
            setupPayrollRules();
            setupScenarios();
            setupScenarioResults();
            setupComparisons();
            setupExports();
            setupAuditLogs();
            setupAdminCredentials();
            log.info("Mongo collections and indexes are initialized.");
        } catch (DataAccessException ex) {
            log.error("Failed to initialize Mongo schemas/indexes: {}", ex.getMessage());
            throw ex;
        }
    }

    private void setupCompanies() {
        String collection = "companies";
        ensureCollection(collection);
        ensureIndex(collection, new Index().on("code", Sort.Direction.ASC).unique().named("uk_companies_code"));
    }

    private void setupUsers() {
        String collection = "users";
        ensureCollection(collection);
        ensureIndex(collection, new Index()
                .on("companyId", Sort.Direction.ASC)
                .on("email", Sort.Direction.ASC)
                .unique()
                .named("uk_users_company_email"));
        ensureIndex(collection, new Index()
                .on("companyId", Sort.Direction.ASC)
                .on("role", Sort.Direction.ASC)
                .named("ix_users_company_role"));
    }

    private void setupEmployees() {
        String collection = "employees";
        ensureCollection(collection);
        ensureIndex(collection, new Index()
                .on("companyId", Sort.Direction.ASC)
                .on("employeeCode", Sort.Direction.ASC)
                .unique()
                .named("uk_employees_company_employee_code"));
        ensureIndex(collection, new Index()
                .on("companyId", Sort.Direction.ASC)
                .named("ix_employees_company"));
        ensureIndex(collection, new CompoundIndexDefinition(
                new Document("fullName", "text").append("email", "text")
        ).named("ix_employees_text_fullname_email"));
    }

    private void setupEmployeeSalaryStructures() {
        String collection = "employee_salary_structures";
        ensureCollection(collection);
        ensureIndex(collection, new Index()
                .on("employeeId", Sort.Direction.ASC)
                .on("version", Sort.Direction.DESC)
                .named("ix_salary_structures_employee_version"));
        ensureIndex(collection, new Index()
                .on("companyId", Sort.Direction.ASC)
                .on("isActive", Sort.Direction.ASC)
                .named("ix_salary_structures_company_active"));
    }

    private void setupPayrollRules() {
        String collection = "payroll_rules";
        ensureCollection(collection);
        ensureIndex(collection, new Index()
                .on("companyId", Sort.Direction.ASC)
                .on("ruleType", Sort.Direction.ASC)
                .on("version", Sort.Direction.DESC)
                .named("ix_rules_company_type_version"));
        ensureIndex(collection, new Index()
                .on("companyId", Sort.Direction.ASC)
                .on("status", Sort.Direction.ASC)
                .named("ix_rules_company_status"));
    }

    private void setupScenarios() {
        String collection = "scenarios";
        ensureCollection(collection);
        ensureIndex(collection, new Index()
                .on("companyId", Sort.Direction.ASC)
                .on("employeeId", Sort.Direction.ASC)
                .on("updatedAt", Sort.Direction.DESC)
                .named("ix_scenarios_company_employee_updated"));
        ensureIndex(collection, new Index()
                .on("companyId", Sort.Direction.ASC)
                .on("name", Sort.Direction.ASC)
                .named("ix_scenarios_company_name"));
    }

    private void setupScenarioResults() {
        String collection = "scenario_results";
        ensureCollection(collection);
        ensureIndex(collection, new Index()
                .on("scenarioId", Sort.Direction.ASC)
                .on("createdAt", Sort.Direction.DESC)
                .named("ix_scenario_results_scenario_created"));
        ensureIndex(collection, new Index()
                .on("companyId", Sort.Direction.ASC)
                .on("createdAt", Sort.Direction.DESC)
                .named("ix_scenario_results_company_created"));
    }

    private void setupComparisons() {
        String collection = "comparisons";
        ensureCollection(collection);
        ensureIndex(collection, new Index()
                .on("companyId", Sort.Direction.ASC)
                .on("createdAt", Sort.Direction.DESC)
                .named("ix_comparisons_company_created"));
    }

    private void setupExports() {
        String collection = "exports";
        ensureCollection(collection);
        ensureIndex(collection, new Index()
                .on("companyId", Sort.Direction.ASC)
                .on("createdAt", Sort.Direction.DESC)
                .named("ix_exports_company_created"));
        ensureIndex(collection, new Index()
                .on("status", Sort.Direction.ASC)
                .named("ix_exports_status"));
    }

    private void setupAuditLogs() {
        String collection = "audit_logs";
        ensureCollection(collection);
        ensureIndex(collection, new Index()
                .on("companyId", Sort.Direction.ASC)
                .on("createdAt", Sort.Direction.DESC)
                .named("ix_audit_logs_company_created"));
        ensureIndex(collection, new Index()
                .on("entityType", Sort.Direction.ASC)
                .on("entityId", Sort.Direction.ASC)
                .on("createdAt", Sort.Direction.DESC)
                .named("ix_audit_logs_entity_created"));
    }

    private void setupAdminCredentials() {
        String collection = "admin_credentials";
        ensureCollection(collection);
        ensureIndex(collection, new Index()
                .on("email", Sort.Direction.ASC)
                .unique()
                .named("uk_admin_credentials_email"));
        ensureIndex(collection, new Index()
                .on("status", Sort.Direction.ASC)
                .named("ix_admin_credentials_status"));
    }

    private void ensureCollection(String collection) {
        if (!mongoTemplate.collectionExists(collection)) {
            mongoTemplate.createCollection(collection);
        }
    }

    private void ensureIndex(String collection, IndexDefinition indexDefinition) {
        mongoTemplate.indexOps(collection).ensureIndex(indexDefinition);
    }
}
