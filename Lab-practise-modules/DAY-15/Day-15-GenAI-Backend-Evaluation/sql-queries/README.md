# SQL Queries

Run against MySQL:

```sql
SOURCE sql-queries/schema.sql;
SOURCE sql-queries/sample-data.sql;
SOURCE sql-queries/select-queries.sql;
SOURCE sql-queries/insert-queries.sql;
SOURCE sql-queries/update-queries.sql;
SOURCE sql-queries/join-queries.sql;
SOURCE sql-queries/group-by-queries.sql;
SOURCE sql-queries/delete-queries.sql;
```

For a disposable environment, execute the Maven SQL test:

```powershell
cd backend-project/student-service
mvn -q -Dtest=SqlScriptVerificationTest test
```
