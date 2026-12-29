import { useEffect, useState } from 'react'

const API_URL = 'https://jsonplaceholder.typicode.com/users'

const mockUsers = [
  { id: 1, name: 'Aarav Sharma', email: 'aarav@example.com', company: { name: 'Local Campus' }, address: { city: 'Vijayawada' } },
  { id: 2, name: 'Meera Rao', email: 'meera@example.com', company: { name: 'Student Labs' }, address: { city: 'Hyderabad' } },
]

export default function ApiDataFetching() {
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [usingMock, setUsingMock] = useState(false)
  const [retryKey, setRetryKey] = useState(0)

  useEffect(() => {
    const controller = new AbortController()

    const fetchUsers = async () => {
      setLoading(true)
      setError('')
      setUsingMock(false)

      try {
        const response = await fetch(API_URL, { signal: controller.signal })
        if (!response.ok) throw new Error(`Request failed with status ${response.status}`)
        const data = await response.json()
        if (!controller.signal.aborted) setUsers(data)
      } catch (fetchError) {
        if (fetchError.name === 'AbortError') return
        setUsers(mockUsers)
        setUsingMock(true)
        setError('Live API unavailable. Showing clearly labelled local mock data.')
      } finally {
        if (!controller.signal.aborted) setLoading(false)
      }
    }

    fetchUsers()
    return () => controller.abort()
  }, [retryKey])

  return (
    <article className="demo-card api-card">
      <div className="api-heading-row">
        <div>
          <h3>API Data Fetching</h3>
          <p className="card-description">Fetched from JSONPlaceholder with AbortController cleanup.</p>
        </div>
        <button className="secondary-button" type="button" onClick={() => setRetryKey((key) => key + 1)}>
          Retry
        </button>
      </div>
      {loading && <p className="loading-message">Loading users...</p>}
      {usingMock && <p className="warning-message">Local mock data fallback</p>}
      {error && <p className="error-message">{error}</p>}
      {!loading && users.length > 0 && (
        <div className="api-table-wrap">
          <table className="api-table">
            <thead>
              <tr><th>ID</th><th>Name</th><th>Email</th><th>Company</th><th>City</th></tr>
            </thead>
            <tbody>
              {users.slice(0, 6).map((user) => (
                <tr key={user.id}>
                  <td>{user.id}</td>
                  <td>{user.name}</td>
                  <td>{user.email}</td>
                  <td>{user.company?.name}</td>
                  <td>{user.address?.city}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </article>
  )
}
