import { useRef, useState } from 'react'

export default function FocusInput() {
  const inputRef = useRef(null)
  const [value, setValue] = useState('')
  const [focusMessage, setFocusMessage] = useState('')

  return (
    <article className="demo-card">
      <h3>Focus Input</h3>
      <p className="card-description">Use <code>useRef</code> to access an input DOM node.</p>
      <label className="field-label" htmlFor="focus-input">Student name</label>
      <input
        id="focus-input"
        ref={inputRef}
        value={value}
        onChange={(event) => setValue(event.target.value)}
        onFocus={() => setFocusMessage('Input focused successfully')}
        placeholder="Enter student name"
      />
      {focusMessage && <p className="status-message">{focusMessage}</p>}
      <div className="button-row">
        <button className="primary-button" type="button" onClick={() => inputRef.current?.focus()}>
          Focus Input
        </button>
        <button className="secondary-button" type="button" onClick={() => setValue('')}>
          Clear Input
        </button>
      </div>
    </article>
  )
}
