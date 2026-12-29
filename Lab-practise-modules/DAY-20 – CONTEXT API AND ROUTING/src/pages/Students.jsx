import { useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { useStudents } from '../context/StudentContext.jsx'

export default function Students() {
  const { students, deleteStudent } = useStudents()
  const [search, setSearch] = useState('')
  const filtered = useMemo(() => {
    const term = search.trim().toLowerCase()
    if (!term) return students
    return students.filter((student) =>
      [student.name, student.email, student.department, student.course].some((value) => value.toLowerCase().includes(term)),
    )
  }, [search, students])

  return (
    <div className="page">
      <div className="page-heading">
        <div><p className="eyebrow">Directory</p><h1>Students</h1></div>
        <Link className="button" to="/students/add">Add Student</Link>
      </div>
      <div className="search-box">
        <label htmlFor="student-search">Search students</label>
        <input id="student-search" value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Name, email, department or course" />
      </div>
      <div className="table-wrap panel">
        {filtered.length === 0 ? <p>No matching student records.</p> : (
          <table>
            <thead><tr><th>Name</th><th>Email</th><th>Department</th><th>Course</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody>{filtered.map((student) => (
              <tr key={student.id}>
                <td><Link to={`/students/${student.id}`}>{student.name}</Link></td><td>{student.email}</td><td>{student.department}</td><td>{student.course}</td>
                <td><span className={`status ${student.status.toLowerCase()}`}>{student.status}</span></td>
                <td><button className="text-button danger-text" type="button" onClick={() => {
                  if (window.confirm(`Delete ${student.name}?`)) deleteStudent(student.id)
                }}>Delete</button></td>
              </tr>
            ))}</tbody>
          </table>
        )}
      </div>
    </div>
  )
}
