import { useEffect, useRef, useState } from 'react'

export default function Timer() {
  const [elapsed, setElapsed] = useState(0)
  const [isRunning, setIsRunning] = useState(false)
  const intervalRef = useRef(null)

  useEffect(() => {
    if (!isRunning) return undefined

    intervalRef.current = window.setInterval(() => {
      setElapsed((seconds) => seconds + 1)
    }, 1000)

    return () => {
      window.clearInterval(intervalRef.current)
      intervalRef.current = null
    }
  }, [isRunning])

  const stopTimer = () => setIsRunning(false)
  const resetTimer = () => {
    setIsRunning(false)
    setElapsed(0)
  }

  return (
    <article className="demo-card">
      <h3>Timer</h3>
      <p className="card-description">One interval is controlled by state and cleaned up with <code>clearInterval</code>.</p>
      <div className="timer-display">{elapsed}s</div>
      <div className="button-row">
        <button className="primary-button" type="button" disabled={isRunning} onClick={() => setIsRunning(true)}>
          Start
        </button>
        <button className="secondary-button" type="button" disabled={!isRunning} onClick={stopTimer}>
          Stop
        </button>
        <button className="danger-button" type="button" onClick={resetTimer}>
          Reset
        </button>
      </div>
    </article>
  )
}
