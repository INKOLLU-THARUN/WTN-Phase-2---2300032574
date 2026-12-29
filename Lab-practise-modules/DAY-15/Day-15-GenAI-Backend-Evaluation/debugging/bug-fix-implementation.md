# Bug-Fix Implementation

`ApiExceptionHandler` now handles validation, not-found, duplicate, unreadable JSON, and illegal argument exceptions.

`StudentService`:
- validates IDs;
- checks duplicate email before save;
- translates missing records;
- uses read-only transactions for reads;
- uses constructor repository injection.

Regression coverage is in `StudentControllerTest` and `StudentServiceTest`.
