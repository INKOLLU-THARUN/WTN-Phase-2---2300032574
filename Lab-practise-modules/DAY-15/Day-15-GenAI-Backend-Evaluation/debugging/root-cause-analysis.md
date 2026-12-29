# Root Cause Analysis

The primary cause of REST 500-style failures in common naïve implementations is missing exception handling at each boundary: validation, persistence, not-found, and JSON parsing. The demonstration explicitly maps these cases.

- Validation: Bean Validation annotations produce `MethodArgumentNotValidException`.
- Not found: repository `Optional.empty()` must be translated to a domain exception.
- Duplicate email: database/repository uniqueness must be translated to a client-safe 400 response.
- Malformed JSON: Spring cannot deserialize the body and raises `HttpMessageNotReadableException`.
- Invalid ID: reject null/non-positive values before repository access.

GenAI-style correction advice was to isolate exception translation in `@RestControllerAdvice`, validate DTO/entity fields, and test each response. The advice was accepted and implemented.
