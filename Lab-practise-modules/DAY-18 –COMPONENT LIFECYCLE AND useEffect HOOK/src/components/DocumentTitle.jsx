import { useEffect, useState } from 'react'

export default function DocumentTitle() {
  const [count, setCount] = useState(0)

  useEffect(() => {
    document.title = `Day 18 · Count ${count}`
  }, [count])

  return (
    <article className="demo-card">
      <h3>Document Title</h3>
      <p className="card-description">The browser title stays synchronized with state.</p>
      <div className="counter-display">Title count: {count}</div>
      <div className="button-row">
        <button className="primary-button" type="button" onClick={() => setCount((value) => value - 1)}>
          Decrement
        </button>
        <button className="secondary-button" type="button" onClick={() => setCount((value) => value + 1)}>
          Increment
        </button>
      </div>
    </article>
  )
}
