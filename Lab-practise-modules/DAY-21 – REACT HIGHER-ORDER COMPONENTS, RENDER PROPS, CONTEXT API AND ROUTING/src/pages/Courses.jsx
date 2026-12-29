import CourseList from '../components/CourseList'
import { courses } from '../data'

export default function Courses() {
  return (
    <main className="page">
      <div className="page-heading">
        <span className="eyebrow">Learning catalog</span>
        <h1>Courses</h1>
        <p>Course records are passed to the HOC-enhanced CourseList component.</p>
      </div>
      <CourseList courses={courses} />
    </main>
  )
}
