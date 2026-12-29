import { useState } from 'react'

export default function StudentStatus({ initialStatus = 'Active', studentName = 'Aarav' }) {
  const [status, setStatus] = useState(initialStatus)
  const toggleStatus = () => setStatus((current) => current === 'Active' ? 'Inactive' : 'Active')

  return (
    <section className="panel status-panel">
      <span className="eyebrow">Status state</span>
      <h2>{studentName}</h2>
      <p>Current status:</p>
      <span className={`status large ${status.toLowerCase()}`}>{status}</span>
      <button type="button" className="secondary-button full" onClick={toggleStatus}>
        Change to {status === 'Active' ? 'Inactive' : 'Active'}
      </button>
    </section>
  )
}
