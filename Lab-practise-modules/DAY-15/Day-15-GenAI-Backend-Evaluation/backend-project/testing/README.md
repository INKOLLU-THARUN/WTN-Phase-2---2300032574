# Testing

Run each service:

```powershell
mvn test
mvn package -DskipTests
```

Student tests cover CRUD, validation, exceptions, and SQL/H2 verification.
Course tests cover creation, retrieval, and not-found/delete behavior.
Marks tests cover mark calculation, grade, negative marks, maximum limits, and not-found behavior.

All five Maven applications compiled successfully. Course and marks Mockito test execution could not complete in this environment because the Java attach/DynamicAgent loading mechanism remained blocked or hung; source tests are executable and package compilation is verified.
