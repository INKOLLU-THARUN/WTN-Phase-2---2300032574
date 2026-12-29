import { useState } from 'react'
import Header from '../components/Header'
import Footer from '../components/Footer'
import FocusInput from '../components/FocusInput'
import PreviousValue from '../components/PreviousValue'
import MutableReference from '../components/MutableReference'
import ComponentLifecycle from '../components/ComponentLifecycle'
import BasicEffect from '../components/BasicEffect'
import DocumentTitle from '../components/DocumentTitle'
import Timer from '../components/Timer'
import WindowResize from '../components/WindowResize'
import ApiDataFetching from '../components/ApiDataFetching'

const initialStudents = [
  { id: 1, name: 'Aarav Sharma', course: 'Computer Science' },
  { id: 2, name: 'Meera Rao', course: 'Information Technology' },
  { id: 3, name: 'Ishaan Verma', course: 'Data Science' },
]

export default function Home() {
  const [students, setStudents] = useState(initialStudents)
  const [form, setForm] = useState({ name: '', course: '' })

  const handleSubmit = (event) => {
    event.preventDefault()
    if (!form.name.trim() || !form.course.trim()) return
    setStudents((items) => [
      ...items,
      { id: Date.now(), name: form.name.trim(), course: form.course.trim() },
    ])
    setForm({ name: '', course: '' })
  }

  return (
    <div className="app-shell" id="top">
      <Header />
      <main>
        <section className="welcome" id="overview">
          <div>
            <p className="eyebrow">Day 18 Practical</p>
            <h1>Student Management Dashboard</h1>
            <p>Explore React refs, component lifecycle, useEffect, timers, resize listeners, and API fetching.</p>
          </div>
          <div className="summary-grid" aria-label="Student summary">
            <article className="summary-card"><span>Students</span><strong>{students.length}</strong></article>
            <article className="summary-card"><span>Courses</span><strong>3</strong></article>
            <article className="summary-card"><span>Demo Status</span><strong>Live</strong></article>
          </div>
        </section>

        <section className="dashboard-section">
          <div className="section-heading">
            <div><p className="eyebrow">Registration</p><h2>Student Information</h2></div>
          </div>
          <div className="registration-layout">
            <form className="demo-card registration-form" onSubmit={handleSubmit}>
              <h3>Register Student</h3>
              <label className="field-label" htmlFor="student-name">Name</label>
              <input
                id="student-name"
                value={form.name}
                onChange={(event) => setForm((current) => ({ ...current, name: event.target.value }))}
                placeholder="Full name"
              />
              <label className="field-label" htmlFor="student-course">Course</label>
              <input
                id="student-course"
                value={form.course}
                onChange={(event) => setForm((current) => ({ ...current, course: event.target.value }))}
                placeholder="Course name"
              />
              <button className="primary-button" type="submit">Register Student</button>
            </form>
            <article className="demo-card student-list-card">
              <h3>Student List</h3>
              <div className="student-list">
                {students.map((student) => (
                  <div className="student-row" key={student.id}>
                    <span className="student-avatar">{student.name.charAt(0)}</span>
                    <div><strong>{student.name}</strong><span>{student.course}</span></div>
                  </div>
                ))}
              </div>
            </article>
          </div>
        </section>

        <section className="dashboard-section" id="refs">
          <div className="section-heading"><div><p className="eyebrow">Part 1</p><h2>React Refs</h2></div></div>
          <div className="demo-grid">
            <FocusInput />
            <PreviousValue />
            <MutableReference />
          </div>
        </section>

        <section className="dashboard-section" id="lifecycle">
          <div className="section-heading"><div><p className="eyebrow">Part 2</p><h2>Component Lifecycle</h2></div></div>
          <ComponentLifecycle />
        </section>

        <section className="dashboard-section" id="effects">
          <div className="section-heading"><div><p className="eyebrow">Part 3</p><h2>useEffect Demonstrations</h2></div></div>
          <div className="demo-grid">
            <BasicEffect />
            <DocumentTitle />
            <Timer />
            <WindowResize />
          </div>
        </section>

        <section className="dashboard-section" id="api">
          <div className="section-heading"><div><p className="eyebrow">Part 4</p><h2>API Data Fetching</h2></div></div>
          <ApiDataFetching />
        </section>
      </main>
      <Footer />
    </div>
  )
}
