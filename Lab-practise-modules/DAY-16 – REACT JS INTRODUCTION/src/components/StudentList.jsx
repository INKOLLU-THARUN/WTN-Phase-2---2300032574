import StudentCard from './StudentCard'

function StudentList({ students }) {
  return (
    <section className="student-section" id="students">
      <div className="section-heading">
        <h2>Student Directory</h2>
        <span className="demo-badge">Showing {students.length} demo records</span>
      </div>
      <div className="student-grid">
        {students.map((student) => (
          <StudentCard key={student.id} student={student} />
        ))}
      </div>
    </section>
  )
}

export default StudentList
