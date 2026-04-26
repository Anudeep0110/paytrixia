# Paytrixia Backend Technical Reference (MongoDB + API)

This document maps the implemented UI pages to backend data contracts, MongoDB collections, and required APIs.

## 1) Scope and Primary UI Modules

The current frontend includes these modules:

- Dashboard
- Employees
- Scenario Builder
- Rule Library
- Comparisons
- Exports
- Settings

These modules imply a backend centered around payroll simulations, rule versioning, auditability, and export workflows.

## 2) Suggested MongoDB Collections

Use `_id` as `ObjectId` in all collections. Add `createdAt`, `updatedAt`, and soft delete (`isDeleted`) where needed.

### 2.1 `companies`

Stores company-level payroll defaults and profile data.

```json
{
  "_id": "ObjectId",
  "name": "Paytrixia Technologies Private Limited",
  "code": "paytrixia-india",
  "headquarterState": "Karnataka",
  "defaultTaxRegime": "new",
  "approvalWorkflowEnabled": true,
  "currency": "INR",
  "timezone": "Asia/Kolkata",
  "createdAt": "Date",
  "updatedAt": "Date"
}
```

Indexes:
- `{ code: 1 }` unique

### 2.2 `users`

Application users (founder, HR, finance, admin).

```json
{
  "_id": "ObjectId",
  "companyId": "ObjectId",
  "name": "Anudeep G",
  "email": "user@company.com",
  "role": "admin",
  "status": "active",
  "createdAt": "Date",
  "updatedAt": "Date"
}
```

Indexes:
- `{ companyId: 1, email: 1 }` unique
- `{ companyId: 1, role: 1 }`

### 2.3 `employees`

Employee master profile shown in Employees page.

```json
{
  "_id": "ObjectId",
  "companyId": "ObjectId",
  "employeeCode": "EMP-1023",
  "fullName": "Aarav Mehta",
  "email": "aarav@company.com",
  "designation": "Senior Software Engineer",
  "location": "Bangalore",
  "ptState": "Karnataka",
  "metroCity": true,
  "taxRegime": "old",
  "status": "active",
  "createdAt": "Date",
  "updatedAt": "Date"
}
```

Indexes:
- `{ companyId: 1, employeeCode: 1 }` unique
- `{ companyId: 1, fullName: "text", email: "text" }`

### 2.4 `employee_salary_structures`

Current and historical salary components for each employee.

```json
{
  "_id": "ObjectId",
  "companyId": "ObjectId",
  "employeeId": "ObjectId",
  "version": 3,
  "effectiveFrom": "Date",
  "effectiveTo": null,
  "components": {
    "basic": 52000,
    "hra": 26000,
    "specialAllowance": 30000,
    "bonus": 16000
  },
  "declarations": {
    "section80C": 150000
  },
  "isActive": true,
  "createdBy": "ObjectId",
  "createdAt": "Date",
  "updatedAt": "Date"
}
```

Indexes:
- `{ employeeId: 1, version: -1 }`
- `{ companyId: 1, isActive: 1 }`

### 2.5 `payroll_rules`

Rule library with versioning for tax, PF, PT, ESI and formulas.

```json
{
  "_id": "ObjectId",
  "companyId": "ObjectId",
  "ruleType": "PT",
  "name": "Karnataka Professional Tax Slab",
  "version": 5,
  "effectiveFrom": "Date",
  "effectiveTo": null,
  "scope": {
    "state": "Karnataka"
  },
  "definition": {
    "slabs": [
      { "min": 0, "max": 14999, "tax": 0 },
      { "min": 15000, "max": 9999999, "tax": 200 }
    ]
  },
  "status": "active",
  "createdBy": "ObjectId",
  "createdAt": "Date",
  "updatedAt": "Date"
}
```

Indexes:
- `{ companyId: 1, ruleType: 1, version: -1 }`
- `{ companyId: 1, status: 1 }`

### 2.6 `scenarios`

Saved simulation setup records.

```json
{
  "_id": "ObjectId",
  "companyId": "ObjectId",
  "name": "FY26-Q1-base-v3",
  "employeeId": "ObjectId",
  "input": {
    "components": {
      "basic": 52000,
      "hra": 26000,
      "specialAllowance": 30000,
      "bonus": 16000
    },
    "taxRegime": "old",
    "ptState": "Karnataka",
    "metroCity": true,
    "declarations": { "section80C": 150000 }
  },
  "status": "draft",
  "scenarioVersion": 3,
  "createdBy": "ObjectId",
  "createdAt": "Date",
  "updatedAt": "Date"
}
```

Indexes:
- `{ companyId: 1, employeeId: 1, updatedAt: -1 }`
- `{ companyId: 1, name: 1 }`

### 2.7 `scenario_results`

Result output for each simulation run.

```json
{
  "_id": "ObjectId",
  "companyId": "ObjectId",
  "scenarioId": "ObjectId",
  "runId": "uuid-string",
  "result": {
    "grossMonthly": 124000,
    "deductions": {
      "pfEmployee": 3600,
      "pt": 200,
      "tds": 15225
    },
    "netMonthly": 104975,
    "annualCostToCompany": 1488000
  },
  "calculationMeta": {
    "ruleVersionSnapshot": {
      "tax": 9,
      "pf": 4,
      "pt": 5
    },
    "calculatedAt": "Date"
  },
  "createdAt": "Date"
}
```

Indexes:
- `{ scenarioId: 1, createdAt: -1 }`
- `{ companyId: 1, createdAt: -1 }`

### 2.8 `comparisons`

Stores comparison sets between two or more scenario results.

```json
{
  "_id": "ObjectId",
  "companyId": "ObjectId",
  "name": "Q1 Hiring Plan vs Baseline",
  "scenarioResultIds": ["ObjectId", "ObjectId"],
  "summaryDelta": {
    "monthlyDelta": 2145,
    "annualDelta": 25740
  },
  "createdBy": "ObjectId",
  "createdAt": "Date"
}
```

Indexes:
- `{ companyId: 1, createdAt: -1 }`

### 2.9 `exports`

Tracks generated files and share links.

```json
{
  "_id": "ObjectId",
  "companyId": "ObjectId",
  "type": "scenario-comparison",
  "format": "pdf",
  "sourceRef": {
    "comparisonId": "ObjectId"
  },
  "status": "completed",
  "fileUrl": "https://storage.example.com/exports/file.pdf",
  "createdBy": "ObjectId",
  "createdAt": "Date",
  "expiresAt": "Date"
}
```

Indexes:
- `{ companyId: 1, createdAt: -1 }`
- `{ status: 1 }`

### 2.10 `audit_logs`

Immutable audit records for trust and compliance.

```json
{
  "_id": "ObjectId",
  "companyId": "ObjectId",
  "actorUserId": "ObjectId",
  "action": "UPDATE_RULE",
  "entityType": "payroll_rule",
  "entityId": "ObjectId",
  "before": {},
  "after": {},
  "ipAddress": "string",
  "userAgent": "string",
  "createdAt": "Date"
}
```

Indexes:
- `{ companyId: 1, createdAt: -1 }`
- `{ entityType: 1, entityId: 1, createdAt: -1 }`

---

## 3) Backend APIs Required (v1)

Base path: `/api/v1`

### 3.1 Auth + Session

- `POST /auth/login`
- `POST /auth/logout`
- `GET /auth/me`

### 3.2 Dashboard

- `GET /dashboard/summary`  
  Returns KPIs: total payroll, gross cost, deductions, active employees.
- `GET /dashboard/trend?from=YYYY-MM&to=YYYY-MM`  
  Returns monthly payroll trend points.
- `GET /dashboard/alerts`  
  Returns alert strips for missing regime, threshold breaches, invalid setup.
- `GET /dashboard/recent-activities`

### 3.3 Employees

- `GET /employees?search=&page=&limit=`
- `POST /employees`
- `GET /employees/:employeeId`
- `PATCH /employees/:employeeId`
- `GET /employees/:employeeId/salary-structures`
- `POST /employees/:employeeId/salary-structures`

### 3.4 Rule Library

- `GET /rules?ruleType=PT&status=active`
- `POST /rules`
- `GET /rules/:ruleId`
- `PATCH /rules/:ruleId`
- `POST /rules/:ruleId/activate` (version switch)
- `GET /rules/active-snapshot`

### 3.5 Scenario Builder

- `POST /scenarios` (create draft)
- `GET /scenarios?employeeId=&status=`
- `GET /scenarios/:scenarioId`
- `PATCH /scenarios/:scenarioId`
- `POST /scenarios/:scenarioId/run`  
  Runs payroll simulation and stores `scenario_results`.
- `GET /scenarios/:scenarioId/results?latest=true`
- `POST /scenarios/:scenarioId/clone`

### 3.6 Comparisons

- `POST /comparisons`  
  Body includes `scenarioResultIds`.
- `GET /comparisons?search=&page=&limit=`
- `GET /comparisons/:comparisonId`
- `GET /comparisons/:comparisonId/table`  
  Returns row-wise diff: item, scenario values, delta.

### 3.7 Exports

- `POST /exports`  
  Create export job (`pdf`/`csv`/`link`) from scenario/comparison/report input.
- `GET /exports?status=&page=&limit=`
- `GET /exports/:exportId`
- `GET /exports/:exportId/download`

### 3.8 Settings + Company Config

- `GET /settings/company`
- `PATCH /settings/company`
- `GET /settings/payroll-defaults`
- `PATCH /settings/payroll-defaults`
- `GET /settings/audit-logs?page=&limit=&entityType=`

---

## 4) Canonical API Response Shape

Use a consistent contract:

```json
{
  "success": true,
  "message": "optional",
  "data": {},
  "meta": {
    "page": 1,
    "limit": 20,
    "total": 120
  },
  "error": null
}
```

Error example:

```json
{
  "success": false,
  "message": "Validation failed",
  "data": null,
  "error": {
    "code": "VALIDATION_ERROR",
    "details": [
      { "field": "taxRegime", "reason": "required" }
    ],
    "referenceId": "ERR-2026-04-26-001"
  }
}
```

## 5) Validation Rules to Match UI

- Never clear user input on validation failure.
- Return inline field errors keyed by field path (e.g. `components.basic`).
- Validate scenario input immediately (backend should still enforce all checks).
- Always return calculation metadata:
  - `calculatedAt`
  - `ruleVersionSnapshot`
  - `scenarioVersion`

## 6) Recommended Backend Delivery Order

1. Employees + salary structures
2. Rule library + versioned rule snapshots
3. Scenario run engine (`/scenarios/:id/run`)
4. Dashboard aggregations
5. Comparisons
6. Exports + signed download links
7. Audit logs and advanced filtering

## 7) Nice-to-Have Next Step

Convert this API list into OpenAPI 3.1 (`openapi.yaml`) and generate request/response DTOs for your Node service layer.
