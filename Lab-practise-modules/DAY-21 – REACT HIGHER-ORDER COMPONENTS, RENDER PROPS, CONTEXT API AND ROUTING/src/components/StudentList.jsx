import withLogger from '../hoc/withLogger'

function StudentList({ students = [] }) {
  if (students.length === 0) {
    return <p className="empty-state">No student records are available.</p>
  }

  return (
    <div className="card-grid">
      {students.map((student) => (
        <article className="info-card" key={student.id}>
          <span className="card-label">Student #{student.id}</span>
          <h3>{student.name}</h3>
          <p>{student.email}</p>
          <p><strong>Department:</strong> {student.department}</p>
        </article>
      ))}
    </div>
  )
}

export default withLogger(StudentList)
