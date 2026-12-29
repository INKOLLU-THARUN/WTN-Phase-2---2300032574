# React Forms

React forms collect user input through controlled components. A component stores each field value in state and updates it through `onChange`.

HTML form events can submit and reload a page. React handlers call `preventDefault()` and manage data with JavaScript.

Example:

```jsx
const [name, setName] = useState('')
<form onSubmit={(event) => event.preventDefault()}>
  <input value={name} onChange={(event) => setName(event.target.value)} />
</form>
```

This project demonstrates text, email, number, password, textarea, select, radio, and checkbox inputs. Multiple fields are managed with object state and a shared `name`-based change handler.
