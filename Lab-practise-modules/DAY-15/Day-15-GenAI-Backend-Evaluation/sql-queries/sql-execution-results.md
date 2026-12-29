# SQL Execution Results

Database used: H2 2.2.224 through an executable JUnit test in `student-service`. Target SQL is MySQL-compatible and should be reviewed for MySQL-specific behavior.

MySQL server TCP connection was not available in the environment (`127.0.0.1` host resolution failed). No MySQL success is claimed.

| Category | Generated | H2 Verification |
|---|---:|---|
| SELECT | 5 | Executed by SQL test/sample |
| INSERT | 3 statements | Verified: 3 -> 4 students |
| UPDATE | 4 statements | Verified: email changed |
| DELETE | 3 statements | Verified: 4 -> 3 students |
| JOIN | 5 | Executed through RunScript |
| GROUP BY | 5 | Executed through RunScript |

The SQL verification JUnit test passed: 1 test, 0 failures, 0 errors.
