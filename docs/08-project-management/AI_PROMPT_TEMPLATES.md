# Route Nova – AI Prompt Templates

Use these templates with AI coding tools. Replace bracketed text.

## Template 1: Create a Flyway migration

```
Read docs/02-database/DATABASE_ARCHITECTURE.md and docs/05-developer-modules/DEVELOPER_X/MODULE_XX.md.

Task: Create Flyway migration V1__init.sql for [database name].
Use the table definitions in the module doc.
Use BIGINT identity, UUID public_id, TIMESTAMPTZ, NUMERIC for money.
Do not add tables not in the module doc.
Output: file path and SQL only.
```

## Template 2: Create JPA entity

```
Read the module doc and migration file.

Task: Create JPA entity for table [table name].
Match column names and types exactly.
Use enums for status fields.
Add getters and setters.
Do not add business logic.
Output: Java file only.
```

## Template 3: Create repository

```
Task: Create Spring Data JPA repository for [Entity].
Add finder methods listed in the module doc.
Do not add custom queries unless listed.
Output: Java file only.
```

## Template 4: Create service method

```
Task: Implement [method name] in [Service].
Follow business rules in the module doc.
Use idempotency where required.
Return the documented response shape.
Do not call other services directly; use events or documented APIs.
Output: Java method with imports.
```

## Template 5: Create controller

```
Task: Create REST controller for [resource].
Follow API_STANDARDS.md and ERROR_HANDLING.md.
Use documented paths and request/response shapes.
Apply role-based authorization.
Output: Java controller only.
```

## Template 6: Create unit tests

```
Task: Write JUnit 5 tests for [class].
Cover happy path and main failure cases.
Use Mockito for dependencies.
Do not test framework code.
Output: test class only.
```

## Template 7: Review generated code

```
Review the following code against:
- Module doc.
- API_STANDARDS.md.
- ERROR_HANDLING.md.
- SECURITY_ARCHITECTURE.md.
- DATABASE_OWNERSHIP.md.

List issues by severity: critical, major, minor.
Do not rewrite code unless asked.
```