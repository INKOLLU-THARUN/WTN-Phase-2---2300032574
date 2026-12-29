import { useState } from 'react'

export default function Counter() {
  const [count, setCount] = useState(0)

  const increment = () => setCount((current) => current + 1)
  const decrement = () => setCount((current) => Math.max(0, current - 1))
  const reset = () => setCount(0)

  let message = 'Choose an action to begin.'
  if (count > 0) message = count === 1 ? 'One student event recorded.' : `${count} student events recorded.`
  if (count >= 10) message = 'Great! The counter reached ten.'

  return (
    <section className="panel counter-panel">
      <div className="panel-heading"><div><span className="eyebrow">State demo</span><h2>Counter</h2></div></div>
      <div className="counter-display" aria-live="polite">{count}</div>
      <p className="counter-message">{message}</p>
      <div className="button-row centered">
        <button type="button" className="secondary-button" onClick={decrement}>− Decrement</button>
        <button type="button" className="primary-button" onClick={increment}>+ Increment</button>
        <button type="button" className="text-button" onClick={reset}>Reset</button>
      </div>
    </section>
  )
}
