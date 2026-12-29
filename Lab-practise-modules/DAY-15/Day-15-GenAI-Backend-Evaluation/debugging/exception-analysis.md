# Exception Debugging Analysis

These are controlled examples in the demonstration project, not fabricated failures from an unavailable existing project.

1. **MethodArgumentNotValidException**: invalid email or empty name. Production controller returns 400 with field details through `ApiExceptionHandler`.
2. **StudentNotFoundException**: missing ID. Production controller returns 404 JSON.
3. **DataIntegrityViolationException**: duplicate email. Service checks the unique email first and the exception handler returns 400.
4. **HttpMessageNotReadableException**: malformed JSON. Handler returns 400 with "Invalid JSON request body".
5. **IllegalArgumentException**: null or non-positive ID. Handler returns 400.

No runtime stack trace was invented. The repository, controller, and test classes demonstrate the corrected behavior.
