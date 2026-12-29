import { useEffect, useState } from 'react'

export default function WindowResize() {
  const [dimensions, setDimensions] = useState({
    width: window.innerWidth,
    height: window.innerHeight,
  })

  useEffect(() => {
    const handleResize = () => {
      setDimensions({
        width: window.innerWidth,
        height: window.innerHeight,
      })
    }

    window.addEventListener('resize', handleResize)
    return () => window.removeEventListener('resize', handleResize)
  }, [])

  return (
    <article className="demo-card">
      <h3>Window Resize</h3>
      <p className="card-description">Resize the browser to update and observe live viewport dimensions.</p>
      <div className="value-grid">
        <div><span>Width</span><strong>{dimensions.width}px</strong></div>
        <div><span>Height</span><strong>{dimensions.height}px</strong></div>
      </div>
    </article>
  )
}
