export default function CourseCard({ title, code, credits = 4 }) {
  return (
    <article className="mini-card">
      <span className="eyebrow">{code}</span>
      <h3>{title}</h3>
      <p>{credits} credits</p>
    </article>
  )
}
