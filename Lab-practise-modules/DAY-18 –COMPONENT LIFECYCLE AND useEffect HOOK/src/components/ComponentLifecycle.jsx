import { useEffect, useState } from 'react'

export default function ComponentLifecycle() {
  const [childVisible, setChildVisible] = useState(true)
  const [updateCount, setUpdateCount] = useState(0)

  return (
    <article className="demo-card lifecycle-card">
      <h3>Component Lifecycle</h3>
      <p className="card-description">Functional components use mount, update, and cleanup effects.</p>
      <div className="button-row">
        <button className="primary-button" type="button" onClick={() => setUpdateCount((count) => count + 1)}>
          Trigger Update
        </button>
        <button className="secondary-button" type="button" onClick={() => setChildVisible((visible) => !visible)}>
          {childVisible ? 'Unmount Child' : 'Mount Child'}
        </button>
      </div>
      <p className="status-message">Updates triggered: {updateCount}</p>
      {childVisible && <LifecycleChild updateCount={updateCount} />}
    </article>
  )
}

function LifecycleChild({ updateCount }) {
  useEffect(() => {
    console.log('Lifecycle: mounted')

    return () => {
      console.log('Lifecycle: cleanup on unmount')
    }
  }, [])

  useEffect(() => {
    if (updateCount === 0) return
    console.log(`Lifecycle: updated (${updateCount})`)
  }, [updateCount])

  return (
    <div className="activity-log" aria-label="Lifecycle activity log">
      <strong>Activity log</strong>
      <div>1. mounted</div>
      {updateCount > 0 && <div>2. updated ({updateCount})</div>}
      <div>{updateCount > 0 ? '3' : '2'}. cleanup runs on unmount</div>
    </div>
  )
}
