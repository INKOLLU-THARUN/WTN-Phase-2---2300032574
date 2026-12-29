# Form Validation

This project validates student data in `src/utils/formValidation.js` instead of relying only on HTML attributes.

Rules include:

- Required student ID, name, email, department, course, year, address, and password fields.
- Names with at least two characters and valid alphabetic separators.
- Email addresses with a domain and dot.
- Indian mobile numbers beginning with 6-9, with an optional `+91` prefix.
- Strong passwords with 8 or more characters, uppercase, lowercase, number, and special character.
- Matching confirm-password values.
- DOB that exists and is not in the future.

Errors appear beside each field and are recalculated after corrected input. Submission is blocked until the full validation result is empty.
