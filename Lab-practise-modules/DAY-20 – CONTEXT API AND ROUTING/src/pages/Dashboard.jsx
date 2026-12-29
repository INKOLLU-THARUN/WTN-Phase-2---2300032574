import { Link } from 'react-router-dom'
import { useStudents } from '../context/StudentContext.jsx'

export default function Dashboard() {
  const { students, clearStudents } = useStudents()
  const active = students.filter((student) => student.status === 'Active').length
  const departments = new Set(students.map((student) => student.department)).size

  const handleClear = () => {
    if (window.confirm('Clear all student records?')) clearStudents()
  }

  return (
    <div className="page">
      <div className="page-heading">
        <div><p className="eyebrow">Overview</p><h1>Dashboard</h1></div>
        <div className="button-row">
          <Link className="button" to="/students/add">Add Student</Link>
          <button className="button danger" type="button" onClick={handleClear}>Clear All</button>
        </div>
      </div>
      <section className="stats-grid">
        <article className="stat-card"><span>Total students</span><strong>{students.length}</strong></article>
        <article className="stat-card"><span>Active students</span><strong>{active}</strong></article>
        <article className="stat-card"><span>Total courses</span><strong>5</strong></article>
        <article className="stat-card"><span>Departments</span><strong>{departments}</strong></article>
      </section>
      <section className="panel">
        <h2>Recent Students</h2>
        {students.length === 0 ? <p>No student records yet.</p> : (
          <div className="table-wrap">
            <table>
              <thead><tr><th>Name</th><th>Department</th><th>Status</th></tr></thead>
              <tbody>{students.slice(-5).reverse().map((student) => (
                <tr key={student.id}><td><Link to={`/students/${student.id}`}>{student.name}</Link></td><td>{student.department}</td><td><span className={`status ${student.status.toLowerCase()}`}>{student.status}</span></td></tr>
              ))}</tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  )
}
