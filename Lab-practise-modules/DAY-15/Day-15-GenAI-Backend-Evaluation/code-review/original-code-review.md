# Original StudentService Review

| Issue ID | Finding | Severity | Suggested correction |
|---|---|---|---|
| SVC-01 | Field injection with `@Autowired` | Medium | Constructor injection |
| SVC-02 | `Optional.get()` can throw NPE/NoSuchElementException | High | `orElseThrow` with domain exception |
| SVC-03 | Update does not load and merge the existing entity | High | Load, apply allowed fields, save |
| SVC-04 | No ID validation | Medium | Reject null/non-positive IDs |
| SVC-05 | No duplicate-email protection | High | Check uniqueness or catch database constraint |
| SVC-06 | No transaction boundaries | Medium | Read-only transactions for reads, write transactions for mutations |
| SVC-07 | No null input validation | Medium | Add explicit guard |
| SVC-08 | Delete missing ID is not distinguished | Medium | Check existence and throw domain not-found |
