# React Event Handling

React passes functions to JSX event attributes. Common events include `onClick`, `onChange`, `onSubmit`, `onMouseOver`, and `onMouseOut`.

Event handlers receive an event object. Form submit handlers call `event.preventDefault()` to stop the browser from refreshing.

`EventHandling.jsx` demonstrates click, input change, submit, mouse-over, and mouse-out behavior. `StudentForm.jsx` uses a controlled form and preventDefault to validate and register a student.
