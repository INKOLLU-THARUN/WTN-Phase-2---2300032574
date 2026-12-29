import { useState } from 'react'

export default function MouseTracker({ render }) {
  const [position, setPosition] = useState({ x: 0, y: 0 })

  const handleMouseMove = (event) => {
    const bounds = event.currentTarget.getBoundingClientRect()
    setPosition({
      x: Math.max(0, Math.round(event.clientX - bounds.left)),
      y: Math.max(0, Math.round(event.clientY - bounds.top)),
    })
  }

  return (
    <div
      className="mouse-tracking-area"
      onMouseMove={handleMouseMove}
      onTouchMove={(event) => {
        const touch = event.touches[0]
        if (!touch) return
        const bounds = event.currentTarget.getBoundingClientRect()
        setPosition({
          x: Math.round(touch.clientX - bounds.left),
          y: Math.round(touch.clientY - bounds.top),
        })
      }}
    >
      {render(position)}
    </div>
  )
}
