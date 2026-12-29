export default function DepartmentCard({ name, count }) {
  return (
    <article className="department-card">
      <span className="department-icon" aria-hidden="true">◆</span>
      <div><h3>{name}</h3><p>{count} students</p></div>
    </article>
  )
}
