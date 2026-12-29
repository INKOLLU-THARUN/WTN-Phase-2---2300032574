# Controlled Components

A controlled input is linked to React state. Its `value` comes from state and its `onChange` handler updates state.

In `StudentForm.jsx`, the `form` object stores every field. `handleChange` copies the current form state, updates the changed field, and clears its error. `handleSubmit` validates values, prevents submission on errors, registers valid data, and resets the form.
