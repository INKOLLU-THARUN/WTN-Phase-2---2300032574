# Student Controller Test Cases

Actual implementation: standalone `backend-project/student-service`, Java 17, Spring Boot 3.3.5, H2, JUnit 5, Mockito.

| ID | Scenario | Input | Expected | Automated Result |
|---|---|---|---|---|
| TC-P01 | Create valid student | Valid name/email/department | 201 and created object | Passed |
| TC-P02 | Get student by ID | ID 2 | 200 and name | Passed |
| TC-P03 | Get all students | No parameters | 200 and list | Passed |
| TC-P04 | Update student | ID 1 valid body | 200 and updated fields | Passed |
| TC-P05 | Delete student | ID 1 | 204 | Passed |
| TC-P06 | Search by name | name=Ash | 200 and matching list | Passed |
| TC-N01 | Student not found | ID 99 | 404 | Passed |
| TC-N02 | Invalid email | bad-email | 400 | Passed |
| TC-N03 | Empty name | name="" | 400 | Passed |
| TC-N04 | Missing fields | no name/email | 400 | Passed |
| TC-N05 | Duplicate email | existing email | 400 | Passed |
| TC-N06 | Invalid ID | ID 0 | IllegalArgumentException/400 | Passed |
| TC-N07 | Malformed JSON | `{bad` | 400 | Passed |
| TC-N08 | Unsupported method | HEAD/other server behavior | 405 where supported | Not tested as a dedicated test |

Maven API/service run: 21 tests, 0 failures, 0 errors, 0 skipped. SQL verification run: 1 test, 0 failures, 0 errors.
