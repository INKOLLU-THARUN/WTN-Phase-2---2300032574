import { useEffect, useState } from 'react'

export default function BasicEffect() {
  const [count, setCount] = useState(0)

  useEffect(() => {
    console.log('BasicEffect: no dependency array ran after render')
  })

  useEffect(() => {
    console.log('BasicEffect: empty dependency array ran once on mount')
  }, [])

  useEffect(() => {
    console.log(`BasicEffect: count dependency changed to ${count}`)
  }, [count])

  return (
    <article className="demo-card">
      <h3>Basic useEffect</h3>
      <p className="card-description">Observe mount, dependency, and every-render effects.</p>
      <div className="counter-display">Count: {count}</div>
      <button className="primary-button" type="button" onClick={() => setCount((value) => value + 1)}>
        Increment Count
      </button>
      <div className="activity-log">
        <div>Effect with no dependency array runs after every render</div>
        <div>Effect with [] ran once on mount</div>
        <div>{count > 0 ? `Effect with [count] ran for count ${count}` : 'Increment count to run [count] effect'}</div>
      </div>
    </article>
  )
}
