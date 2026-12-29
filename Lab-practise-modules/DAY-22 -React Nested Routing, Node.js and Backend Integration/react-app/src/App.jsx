import { useEffect, useState } from 'react'
import { NavLink, Navigate, Outlet, Route, Routes, useNavigate, useParams } from 'react-router-dom'
import { endpoints, fetchNodeStudent, fetchNodeStudents, springRequest, useMockApi } from './api'
import './App.css'

const emptyStudent = { name: '', email: '', department: '', course: '', year: '' }
const mockKey = 'day22-demo-students'

function readMockStudents() {
  try {
    return JSON.parse(localStorage.getItem(mockKey) || 'null')
  } catch {
    return null
  }
}

function writeMockStudents(students) {
  localStorage.setItem(mockKey, JSON.stringify(students))
}

async function listStudents(initialStudents) {
  if (!useMockApi) {
    const data = await springRequest(endpoints.springStudents)
    return data.students || data
  }
  const stored = readMockStudents()
  if (stored) return stored
  writeMockStudents(initialStudents)
  return initialStudents
}

async function createStudent(student, initialStudents) {
  if (!useMockApi) {
    return springRequest(endpoints.springStudents, { method: 'POST', body: JSON.stringify(student) })
  }
  const students = await listStudents(initialStudents)
  const next = { ...student, id: Math.max(0, ...students.map((item) => Number(item.id))) + 1 }
  writeMockStudents([...students, next])
  return next
}

async function updateStudent(id, student, initialStudents) {
  if (!useMockApi) {
    return springRequest(`${endpoints.springStudents}/${encodeURIComponent(id)}`, { method: 'PUT', body: JSON.stringify(student) })
  }
  const students = await listStudents(initialStudents)
  const updated = students.map((item) => String(item.id) === String(id) ? { ...item, ...student } : item)
  writeMockStudents(updated)
  return updated.find((item) => String(item.id) === String(id))
}

async function deleteStudent(id, initialStudents) {
  if (!useMockApi) {
    await springRequest(`${endpoints.springStudents}/${encodeURIComponent(id)}`, { method: 'DELETE' })
    return
  }
  const students = await listStudents(initialStudents)
  writeMockStudents(students.filter((item) => String(item.id) !== String(id)))
}

function Layout() {
  return (
    <div className="app-shell">
      <header className="topbar">
        <NavLink className="brand" to="/home">StudentHub</NavLink>
        <nav aria-label="Main navigation">
          <NavLink to="/home">Home</NavLink>
          <NavLink to="/students">Students</NavLink>
          <NavLink to="/about">About</NavLink>
        </nav>
      </header>
      <main className="content"><Outlet /></main>
    </div>
  )
}

function Home() {
  return (
    <section className="hero-card">
      <p className="eyebrow">Day 22 Lab</p>
      <h1>Student Management System</h1>
      <p>Explore nested routes and connect React with Node.js and Spring Boot REST APIs.</p>
      <NavLink className="primary-button" to="/students">Open dashboard</NavLink>
    </section>
  )
}

function StudentLayout() {
  return (
    <section>
      <Outlet />
    </section>
  )
}

function StatusMessage({ message }) {
  if (!message) return null
  return <div className={`status ${message.type}`} role="status">{message.text}</div>
}

function StudentList() {
  const [nodeStudents, setNodeStudents] = useState([])
  const [students, setStudents] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState(null)
  const navigate = useNavigate()

  async function loadStudents() {
    setLoading(true)
    setError('')
    try {
      const source = await fetchNodeStudents()
      setNodeStudents(source)
      const managed = await listStudents(source)
      setStudents(managed)
    } catch (requestError) {
      setError(`Unable to load Node.js data: ${requestError.message}`)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { loadStudents() }, [])

  async function handleDelete(student) {
    if (!window.confirm(`Delete ${student.name}?`)) return
    try {
      await deleteStudent(student.id, nodeStudents)
      setStatus({ type: 'success', text: `${student.name} was deleted.` })
      await loadStudents()
    } catch (requestError) {
      setStatus({ type: 'error', text: `Delete failed: ${requestError.message}` })
    }
  }

  const term = search.trim().toLowerCase()
  const filtered = students.filter((student) =>
    [student.id, student.name, student.department, student.course]
      .some((value) => String(value || '').toLowerCase().includes(term))
  )

  return (
    <div>
      <div className="page-heading">
        <div>
          <p className="eyebrow">Dashboard</p>
          <h1>Students</h1>
        </div>
        <NavLink className="primary-button" to="/students/add">+ Add Student</NavLink>
      </div>

      <div className="metrics">
        <div className="metric"><span>Total students</span><strong>{loading ? '—' : students.length}</strong></div>
        <div className="metric"><span>Data source</span><strong>{useMockApi ? 'Demo mode' : 'Spring Boot'}</strong></div>
        {useMockApi && <div className="metric"><span>Node.js API</span><strong>Verified locally</strong></div>}
      </div>

      <StatusMessage message={status} />
      {loading && <div className="loading">Loading students...</div>}
      {error && <div className="status error">{error}</div>}
      {!loading && !error && students.length === 0 && <div className="empty-state">No students are available.</div>}

      {!loading && !error && students.length > 0 && (
        <>
          <div className="search-row">
            <input
              type="search"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              placeholder="Search name, ID, department, or course"
              aria-label="Search students"
            />
            <span>{filtered.length} result(s)</span>
          </div>
          {filtered.length === 0 ? (
            <div className="empty-state">No students match your search.</div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>ID</th><th>Name</th><th>Department</th><th>Course</th><th>Year</th><th>Actions</th></tr>
                </thead>
                <tbody>
                  {filtered.map((student) => (
                    <tr key={student.id}>
                      <td>{student.id}</td>
                      <td>{student.name}</td>
                      <td>{student.department}</td>
                      <td>{student.course}</td>
                      <td>{student.year}</td>
                      <td className="actions">
                        <button onClick={() => navigate(`/students/${student.id}`)}>View</button>
                        <button onClick={() => navigate(`/students/edit/${student.id}`)}>Edit</button>
                        <button className="danger" onClick={() => handleDelete(student)}>Delete</button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </>
      )}
    </div>
  )
}

function StudentDetails() {
  const { id } = useParams()
  const [student, setStudent] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    setLoading(true)
    setError('')
    fetchNodeStudent(id)
      .then((item) => { if (active) setStudent(item) })
      .catch((requestError) => { if (active) setError(requestError.message) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [id])

  if (loading) return <div className="loading">Loading student details...</div>
  if (error) return (
    <div className="empty-state">
      <h2>Student not found</h2>
      <p>{error}</p>
      <NavLink className="secondary-button" to="/students">Back to Students</NavLink>
    </div>
  )

  return (
    <article className="detail-card">
      <p className="eyebrow">Student #{student.id}</p>
      <h1>{student.name}</h1>
      <dl>
        <div><dt>Email</dt><dd>{student.email}</dd></div>
        <div><dt>Department</dt><dd>{student.department}</dd></div>
        <div><dt>Course</dt><dd>{student.course}</dd></div>
        <div><dt>Year</dt><dd>{student.year}</dd></div>
      </dl>
      <NavLink className="secondary-button" to="/students">Back to Students</NavLink>
    </article>
  )
}

function StudentForm({ mode = 'add' }) {
  const { id } = useParams()
  const navigate = useNavigate()
  const [form, setForm] = useState(emptyStudent)
  const [errors, setErrors] = useState({})
  const [status, setStatus] = useState(null)
  const [submitting, setSubmitting] = useState(false)
  const [loading, setLoading] = useState(mode === 'edit')

  useEffect(() => {
    if (mode !== 'edit') return
    let active = true
    Promise.resolve(useMockApi
      ? fetchNodeStudents().then((source) => (readMockStudents() || source).find((item) => String(item.id) === String(id)))
      : springRequest(`${endpoints.springStudents}/${encodeURIComponent(id)}`).then((data) => data.student || data))
      .then((student) => {
        if (!student) throw new Error('Student not found')
        if (active) setForm({
          name: student.name || '',
          email: student.email || '',
          department: student.department || '',
          course: student.course || '',
          year: student.year || ''
        })
      })
      .catch((requestError) => setStatus({ type: 'error', text: requestError.message }))
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [id, mode])

  function validate() {
    const nextErrors = {}
    if (!form.name.trim()) nextErrors.name = 'Name is required.'
    if (!form.email.trim()) nextErrors.email = 'Email is required.'
    else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) nextErrors.email = 'Enter a valid email address.'
    if (!form.department.trim()) nextErrors.department = 'Department is required.'
    if (!form.course.trim()) nextErrors.course = 'Course is required.'
    if (!form.year) nextErrors.year = 'Year is required.'
    setErrors(nextErrors)
    return Object.keys(nextErrors).length === 0
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setStatus(null)
    if (!validate()) return
    setSubmitting(true)
    try {
      const payload = { ...form, year: Number(form.year) }
      if (mode === 'edit') {
        await updateStudent(id, payload, [])
        setStatus({ type: 'success', text: 'Student updated successfully.' })
      } else {
        await createStudent(payload, [])
        setStatus({ type: 'success', text: 'Student registered successfully.' })
      }
      window.setTimeout(() => navigate('/students'), 500)
    } catch (requestError) {
      setStatus({ type: 'error', text: `Submission failed: ${requestError.message}` })
    } finally {
      setSubmitting(false)
    }
  }

  function setField(name, value) {
    setForm((current) => ({ ...current, [name]: value }))
  }

  if (loading) return <div className="loading">Loading student form...</div>

  return (
    <div className="form-card">
      <p className="eyebrow">{mode === 'edit' ? 'Update record' : 'New student'}</p>
      <h1>{mode === 'edit' ? 'Edit Student' : 'Student Registration'}</h1>
      <StatusMessage message={status} />
      <form onSubmit={handleSubmit} noValidate>
        {[
          ['name', 'Name', 'text'],
          ['email', 'Email', 'email'],
          ['department', 'Department', 'text'],
          ['course', 'Course', 'text']
        ].map(([name, label, type]) => (
          <label key={name}>
            {label}
            <input type={type} value={form[name]} onChange={(event) => setField(name, event.target.value)} />
            {errors[name] && <span className="field-error">{errors[name]}</span>}
          </label>
        ))}
        <label>
          Year
          <select value={form.year} onChange={(event) => setField('year', event.target.value)}>
            <option value="">Select year</option>
            {[1, 2, 3, 4].map((year) => <option key={year} value={year}>{year}</option>)}
          </select>
          {errors.year && <span className="field-error">{errors.year}</span>}
        </label>
        <div className="form-actions">
          <button className="primary-button" type="submit" disabled={submitting}>
            {submitting ? 'Saving...' : mode === 'edit' ? 'Update Student' : 'Register Student'}
          </button>
          <NavLink className="secondary-button" to="/students">Cancel</NavLink>
        </div>
      </form>
    </div>
  )
}

function About() {
  return (
    <section className="info-card">
      <p className="eyebrow">About this lab</p>
      <h1>Nested Routing and Backend Integration</h1>
      <p>This application demonstrates React Router, dynamic routes, Node.js HTTP APIs, and configurable Spring Boot REST integration.</p>
    </section>
  )
}

function NotFound() {
  return (
    <div className="empty-state">
      <h1>Page not found</h1>
      <NavLink className="secondary-button" to="/home">Go Home</NavLink>
    </div>
  )
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Navigate to="/home" replace />} />
      <Route element={<Layout />}>
        <Route path="/home" element={<Home />} />
        <Route path="/students" element={<StudentLayout />}>
          <Route index element={<StudentList />} />
          <Route path="add" element={<StudentForm />} />
          <Route path="edit/:id" element={<StudentForm mode="edit" />} />
          <Route path=":id" element={<StudentDetails />} />
        </Route>
        <Route path="/about" element={<About />} />
        <Route path="*" element={<NotFound />} />
      </Route>
    </Routes>
  )
}
