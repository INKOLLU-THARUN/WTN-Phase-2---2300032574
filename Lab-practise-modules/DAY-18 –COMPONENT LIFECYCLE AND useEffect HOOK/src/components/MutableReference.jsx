import { useRef, useState } from 'react'

export default function MutableReference() {
  const refCount = useRef(0)
  const [renderCount, setRenderCount] = useState(0)
  const [displayValue, setDisplayValue] = useState(0)

  return (
    <article className="demo-card">
      <h3>Mutable Reference</h3>
      <p className="card-description">Changing a ref does not trigger a re-render.</p>
      <div className="value-grid">
        <div><span>Ref value</span><strong>{displayValue}</strong></div>
        <div><span>Render count</span><strong>{renderCount}</strong></div>
      </div>
      <div className="button-row">
        <button className="primary-button" type="button" onClick={() => { refCount.current += 1 }}>
          Increment Ref
        </button>
        <button className="secondary-button" type="button" onClick={() => {
          setDisplayValue(refCount.current)
          setRenderCount((count) => count + 1)
        }}>
          Re-render
        </button>
      </div>
    </article>
  )
}
