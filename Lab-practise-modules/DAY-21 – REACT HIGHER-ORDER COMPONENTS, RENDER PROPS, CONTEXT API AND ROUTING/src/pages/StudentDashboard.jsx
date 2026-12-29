import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import StudentList from '../components/StudentList'
import CourseList from '../components/CourseList'
import { courses, students } from '../data'

export default function StudentDashboard() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <main className="page dashboard">
      <div className="dashboard-header">
        <div>
          <span className="eyebrow">Student Dashboard</span>
          <h1>Welcome, {user?.name}</h1>
          <p>{user?.role} · Last login: {user?.lastLogin}</p>
        </div>
        <button className="button secondary" type="button" onClick={handleLogout}>Logout</button>
      </div>

      <section className="summary-grid">
        <article><span>Students</span><strong>{students.length}</strong></article>
        <article><span>Courses</span><strong>{courses.length}</strong></article>
        <article><span>Departments</span><strong>4</strong></article>
      </section>
      <section className="dashboard-section">
        <h2>Student Records</h2>
        <StudentList students={students} />
      </section>
      <section className="dashboard-section">
        <h2>Course Records</h2>
        <CourseList courses={courses} />
      </section>
    </main>
  )
}
