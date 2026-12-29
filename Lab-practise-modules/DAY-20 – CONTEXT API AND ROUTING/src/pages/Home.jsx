import { Link } from 'react-router-dom'
import { useStudents } from '../context/StudentContext.jsx'

export default function Home() {
  const { students } = useStudents()
  return (
    <div className="page">
      <section className="hero-panel">
        <div>
          <p className="eyebrow">Day 20 Lab Project</p>
          <h1>Student Management System</h1>
          <p>Explore React HOCs, render props, Context API, protected routes and dynamic routing in one application.</p>
          <div className="button-row">
            <Link className="button" to="/dashboard">Open dashboard</Link>
            <Link className="button secondary" to="/students">View students</Link>
          </div>
        </div>
        <div className="hero-stat">
          <strong>{students.length}</strong>
          <span>registered students</span>
        </div>
      </section>
      <section className="card-grid">
        <article className="card"><h2>Shared state</h2><p>Students, theme and authentication are shared through React Context.</p></article>
        <article className="card"><h2>Client routing</h2><p>Navigate between pages without full browser reloads.</p></article>
        <article className="card"><h2>Browser persistence</h2><p>Students and theme preferences persist in localStorage.</p></article>
      </section>
    </div>
  )
}
