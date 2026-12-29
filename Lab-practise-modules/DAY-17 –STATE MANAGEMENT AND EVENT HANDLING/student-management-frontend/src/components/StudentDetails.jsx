export default function StudentDetails({ student }) {
  if (!student) return <p className="empty-message">No student selected.</p>

  return (
    <article className="student-details">
      <h3>{student.name}</h3>
      <dl>
        <div><dt>Student ID</dt><dd>{student.studentId}</dd></div>
        <div><dt>Email</dt><dd>{student.email}</dd></div>
        <div><dt>Department</dt><dd>{student.department}</dd></div>
        <div><dt>Course</dt><dd>{student.course}</dd></div>
        <div><dt>Year</dt><dd>{student.year}</dd></div>
        <div><dt>Status</dt><dd>{student.status}</dd></div>
      </dl>
    </article>
  )
}
