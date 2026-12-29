export default function StudentCard({
  name = 'Unnamed Student',
  department = 'General',
  course = 'Not assigned',
  year = 'N/A',
  status = 'Inactive',
}) {
  return (
    <article className="student-card">
      <div className="avatar" aria-hidden="true">{name.charAt(0)}</div>
      <div>
        <h3>{name}</h3>
        <p>{department}</p>
      </div>
      <span className={`status ${status.toLowerCase()}`}>{status}</span>
      <p className="muted">{course} · Year {year}</p>
    </article>
  )
}
