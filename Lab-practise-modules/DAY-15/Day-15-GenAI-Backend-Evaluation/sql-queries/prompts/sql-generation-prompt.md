# SQL Generation Prompt Evidence

## Prompt
"Create a MySQL-compatible student, course, and marks schema with keys and constraints; then generate SELECT, INSERT, UPDATE, DELETE, JOIN, and GROUP BY scripts."

## Verification
The scripts were executed in H2 as a compatible local database through `SqlScriptVerificationTest`. MySQL-specific execution was not claimed because no accessible MySQL server was verified.
