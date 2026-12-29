import withLogger from '../hoc/withLogger'

function CourseList({ courses = [] }) {
  if (courses.length === 0) {
    return <p className="empty-state">No course records are available.</p>
  }

  return (
    <div className="card-grid">
      {courses.map((course) => (
        <article className="info-card course-card" key={course.id}>
          <span className="card-label">Course #{course.id}</span>
          <h3>{course.name}</h3>
          <p><strong>Duration:</strong> {course.duration}</p>
        </article>
      ))}
    </div>
  )
}

export default withLogger(CourseList)
