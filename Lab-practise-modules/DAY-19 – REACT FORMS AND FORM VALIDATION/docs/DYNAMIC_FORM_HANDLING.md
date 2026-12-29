# Dynamic Form Handling

The dashboard maintains a student array in React state and updates it immutably:

- Add: append a new student.
- Edit: map over the array and replace the matching student.
- Delete: filter out the matching student ID.
- Clear: replace the array with an empty array.
- Search/filter: derive a new displayed array without mutating saved records.

Student IDs are unique keys. Delete operations require browser confirmation. Successful and failed operations produce visible notifications.
