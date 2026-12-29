import { useState } from 'react'
import { useAuth } from '../context/AuthContext.jsx'
import { useTheme } from '../context/ThemeContext.jsx'
import { useStudents } from '../context/StudentContext.jsx'
import { withLoading } from '../components/withLoading.jsx'
import { withAuth } from '../components/withAuth.jsx'
import { withPageTitle } from '../components/withPageTitle.jsx'
import MouseTracker from '../components/MouseTracker.jsx'

function StudentListDemo({ students }) {
  return <ul className="demo-list">{students.map((student) => <li key={student.id}>{student.name}</li>)}</ul>
}

function ProtectedDemo() {
  return <div className="alert success">Protected demo content is visible.</div>
}

const LoadingStudentList = withLoading(StudentListDemo)
const AuthProtectedDemo = withAuth(ProtectedDemo)
const TitleDemo = withPageTitle('React Learning Demonstrations', function Demo() {
  return <p>The document title is managed by a page-title HOC.</p>
})

export default function Learning() {
  const [loading, setLoading] = useState(false)
  const { isAuthenticated } = useAuth()
  const { theme } = useTheme()
  const { students } = useStudents()

  return (
    <div className="page">
      <p className="eyebrow">Advanced React demonstrations</p>
      <h1>Learning Lab</h1>
      <div className="learning-grid">
        <section className="panel">
          <h2>Higher-Order Components</h2>
          <button className="button secondary" type="button" onClick={() => setLoading((value) => !value)}>
            {loading ? 'Show student list' : 'Demonstrate loading'}
          </button>
          <LoadingStudentList loading={loading} students={students} />
          <h3>Authentication HOC</h3>
          <AuthProtectedDemo isAuthenticated={isAuthenticated} />
          <TitleDemo />
        </section>
        <section className="panel">
          <h2>Render Props</h2>
          <MouseTracker render={({ x, y }) => (
            <div>
              <p className="position-text">Mouse position: X {Math.round(x)}, Y {Math.round(y)}</p>
            </div>
          )} />
          <MouseTracker render={({ x, y }) => (
            <span className="mouse-dot" style={{ transform: `translate(${x}px, ${y}px)` }} />
          )} />
        </section>
        <section className="panel">
          <h2>Context API</h2>
          <p>Current theme: <strong>{theme}</strong></p>
          <p>Shared student count: <strong>{students.length}</strong></p>
          <p>Authentication state: <strong>{isAuthenticated ? 'Logged in' : 'Logged out'}</strong></p>
        </section>
      </div>
    </div>
  )
}
