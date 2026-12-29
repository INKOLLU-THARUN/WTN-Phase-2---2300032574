export default function Courses() {
  const courses = [
    ['Full Stack Development', 'React, Node.js and databases', 'Computer Science'],
    ['React Fundamentals', 'Components, hooks and routing', 'Information Technology'],
    ['Database Systems', 'Relational data and SQL', 'Computer Science'],
    ['Embedded Systems', 'Hardware and software integration', 'Electronics'],
  ]
  return (
    <div className="page">
      <p className="eyebrow">Catalog</p><h1>Courses</h1>
      <section className="card-grid">{courses.map(([name, description, department]) => (
        <article className="card" key={name}><h2>{name}</h2><p>{description}</p><span className="tag">{department}</span></article>
      ))}</section>
    </div>
  )
}
