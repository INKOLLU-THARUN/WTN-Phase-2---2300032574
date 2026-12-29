function StudentCard({ student }) {
  const initials = student.name
    .split(' ')
    .map((part) => part[0])
    .join('')
    .slice(0, 2)

  return (
    <article className="student-card">
      <div className="student-avatar" aria-hidden="true">{initials}</div>
      <div className="student-info">
        <h3>{student.name}</h3>
        <p>{student.email}</p>
        <p>{student.department}</p>
      </div>
      <div className="student-meta">
        <strong>{student.id}</strong>
        {student.course}
      </div>
    </article>
  )
}

export default StudentCard
