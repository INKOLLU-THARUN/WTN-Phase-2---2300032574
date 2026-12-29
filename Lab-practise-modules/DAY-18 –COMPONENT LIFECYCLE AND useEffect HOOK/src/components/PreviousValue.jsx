import { useEffect, useRef, useState } from 'react'

export default function PreviousValue() {
  const [name, setName] = useState('')
  const previousNameRef = useRef('')
  const [previousName, setPreviousName] = useState('')

  useEffect(() => {
    setPreviousName(previousNameRef.current)
    previousNameRef.current = name
  }, [name])

  return (
    <article className="demo-card">
      <h3>Previous Value</h3>
      <p className="card-description">A ref remembers the last value while the effect runs after updates.</p>
      <label className="field-label" htmlFor="previous-name">Student name</label>
      <input
        id="previous-name"
        value={name}
        onChange={(event) => setName(event.target.value)}
        placeholder="Type a name"
      />
      <div className="value-grid">
        <div><span>Current</span><strong>{name || 'Not entered'}</strong></div>
        <div><span>Previous</span><strong>{previousName || 'None'}</strong></div>
      </div>
    </article>
  )
}
