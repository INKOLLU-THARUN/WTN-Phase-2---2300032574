# Browser localStorage

`localStorage` stores key/value strings in the browser.

- `setItem()` saves a value.
- `getItem()` reads a value.
- `removeItem()` removes a value.
- `JSON.stringify()` converts the student array to a string.
- `JSON.parse()` converts it back to an array.

The `useStudentStorage` hook loads records once and saves them whenever the student array changes. Invalid JSON and missing arrays safely fall back to sample data.

This is browser-side demonstration storage, not a production database. Password fields are excluded and are never saved in localStorage.
