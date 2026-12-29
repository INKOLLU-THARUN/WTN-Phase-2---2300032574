export default function StudentTable({ students, onEdit, onDelete }) {
  if (students.length === 0) {
    return <div className="empty-state">No students to display. Register a student or adjust your filters.</div>
  }

  return (
    <div className="table-wrap">
      <table className="student-table">
        <thead>
          <tr>
            <th>Student ID</th>
            <th>Full Name</th>
            <th>Email</th>
            <th>Phone</th>
            <th>Department</th>
            <th>Course</th>
            <th>Year</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {students.map((student) => (
            <tr key={student.studentId}>
              <td>{student.studentId}</td>
              <td>{student.fullName}</td>
              <td>{student.email}</td>
              <td>{student.phone}</td>
              <td>{student.department}</td>
              <td>{student.course}</td>
              <td>{student.year}</td>
              <td>
                <div className="table-actions">
                  <button type="button" className="secondary-button" onClick={() => onEdit(student)}>Edit</button>
                  <button type="button" className="danger-button" onClick={() => onDelete(student.studentId)}>Delete</button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
