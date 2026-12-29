import { Link } from 'react-router-dom'

export default function Home() {
  return (
    <main>
      <section className="hero-section">
        <div>
          <span className="eyebrow">Student Management System</span>
          <h1>Manage learning, students, and courses from one clear workspace.</h1>
          <p>Explore React patterns, protected navigation, and shared authentication in this Day 21 practical application.</p>
          <div className="button-row">
            <Link className="button primary" to="/students">View Students</Link>
            <Link className="button secondary" to="/courses">Explore Courses</Link>
          </div>
        </div>
        <div className="hero-panel">
          <strong>4</strong>
          <span>Feature areas to explore</span>
        </div>
      </section>
      <section className="feature-grid">
        <article><span>01</span><h2>Students</h2><p>View and organize complete student records.</p></article>
        <article><span>02</span><h2>Courses</h2><p>Browse courses and their learning durations.</p></article>
        <article><span>03</span><h2>Protected Access</h2><p>Sign in to open the student dashboard.</p></article>
      </section>
    </main>
  )
}
