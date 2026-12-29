import StudentList from '../components/StudentList'
import { students } from '../data'

export default function Student() {
  return (
    <main className="page">
      <div className="page-heading">
        <span className="eyebrow">Student directory</span>
        <h1>Students</h1>
        <p>Student records are passed to the HOC-enhanced StudentList component.</p>
      </div>
      <StudentList students={students} />
    </main>
  )
}
