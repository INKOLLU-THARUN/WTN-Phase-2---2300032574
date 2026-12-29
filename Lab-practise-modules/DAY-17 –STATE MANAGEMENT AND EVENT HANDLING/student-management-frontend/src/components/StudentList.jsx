export default function StudentList({ students, onRemove, onToggleStatus, onUpdateName, onSelect }) {
  if (students.length === 0) {
    return <div className="empty-message">No students yet. Register a student to begin.</div>
  }

  return (
    <div className="student-table">
      {students.map((student) => (
        <article className="student-row" key={student.id} onClick={() => onSelect(student)}>
          <div className="avatar" aria-hidden="true">{student.name.charAt(0)}</div>
          <div className="student-name">
            <strong>{student.name}</strong>
            <span>{student.studentId}</span>
          </div>
          <div className="student-meta"><span>{student.department}</span><small>{student.course}</small></div>
          <button
            type="button"
            className={`status ${student.status.toLowerCase()}`}
            onClick={(event) => { event.stopPropagation(); onToggleStatus(student.id) }}
          >
            {student.status}
          </button>
          <button
            type="button"
            className="icon-button"
            title={`Update ${student.name}`}
            aria-label={`Update ${student.name}`}
            onClick={(event) => { event.stopPropagation(); onUpdateName(student.id) }}
          >✎</button>
          <button
            type="button"
            className="icon-button danger"
            title={`Delete ${student.name}`}
            aria-label={`Delete ${student.name}`}
            onClick={(event) => { event.stopPropagation(); onRemove(student.id) }}
          >×</button>
        </article>
      ))}
    </div>
  )
}
