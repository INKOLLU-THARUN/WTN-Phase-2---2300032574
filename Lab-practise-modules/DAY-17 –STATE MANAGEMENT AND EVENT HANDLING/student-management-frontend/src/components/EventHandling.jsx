import { useState } from 'react'

export default function EventHandling() {
  const [hovered, setHovered] = useState(false)
  const [inputValue, setInputValue] = useState('')
  const [message, setMessage] = useState('Submit the event demo form.')

  const handleSubmit = (event) => {
    event.preventDefault()
    setMessage(inputValue.trim() ? `Hello, ${inputValue.trim()}!` : 'Please enter a name first.')
  }

  return (
    <section className="panel event-panel" onMouseOver={() => setHovered(true)} onMouseOut={() => setHovered(false)}>
      <span className="eyebrow">Event handling</span>
      <h2>{hovered ? 'Mouse is over this panel' : 'Interactive Events'}</h2>
      <button type="button" className="primary-button" onClick={() => setMessage('The click event works!')}>
        Click me
      </button>
      <form className="event-form" onSubmit={handleSubmit}>
        <label htmlFor="event-name">Input change event</label>
        <input
          id="event-name"
          value={inputValue}
          onChange={(event) => setInputValue(event.target.value)}
          placeholder="Type a name"
        />
        <button type="submit" className="secondary-button">Submit</button>
      </form>
      <p className="event-message" aria-live="polite">{message}</p>
    </section>
  )
}
