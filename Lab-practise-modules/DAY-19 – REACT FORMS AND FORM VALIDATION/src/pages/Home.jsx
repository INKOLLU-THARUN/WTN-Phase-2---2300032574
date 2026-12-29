import { useState } from 'react'
import Header from '../components/Header'
import Footer from '../components/Footer'
import FormBasics from '../components/FormBasics'
import StudentRegistrationForm from '../components/StudentRegistrationForm'
import DynamicStudentForm from '../components/DynamicStudentForm'
import FormValidationPlayground from './FormValidationPlayground'
import { useStudentStorage } from '../hooks/useStudentStorage'

export default function Home() {
  const { students, setStudents, clearStudents } = useStudentStorage()
  const [editingStudent, setEditingStudent] = useState(null)
  const [notification, setNotification] = useState(null)
  const [search, setSearch] = useState('')
  const [department, setDepartment] = useState('')

  const notify = (message, type = 'success') => {
    setNotification({ message, type })
  }

  const handleStudentSubmit = (student) => {
    const duplicate = students.some(
      (item) => item.studentId.toLowerCase() === student.studentId.toLowerCase()
        && item.studentId !== editingStudent?.studentId,
    )
    if (duplicate) {
      notify(`Student ID ${student.studentId} already exists.`, 'error')
      return false
    }

    if (editingStudent) {
      setStudents((current) => current.map((item) =>
        item.studentId === editingStudent.studentId ? { ...item, ...student } : item,
      ))
      setEditingStudent(null)
      notify('Student information updated successfully.')
    } else {
      setStudents((current) => [...current, student])
      notify('Student registered successfully.')
    }
    return true
  }

  const handleEdit = (student) => {
    setEditingStudent(student)
    document.querySelector('#registration')?.scrollIntoView({ behavior: 'smooth' })
  }

  const handleDelete = (studentId) => {
    const student = students.find((item) => item.studentId === studentId)
    if (window.confirm(`Delete ${student?.fullName || 'this student'}? This action cannot be undone.`)) {
      setStudents((current) => current.filter((item) => item.studentId !== studentId))
      if (editingStudent?.studentId === studentId) setEditingStudent(null)
      notify('Student deleted successfully.')
    }
  }

  const handleClearAll = () => {
    if (window.confirm('Clear all registered student records from this browser?')) {
      clearStudents()
      setEditingStudent(null)
      notify('All student records cleared.')
    }
  }

  const filteredStudents = students.filter((student) => {
    const query = search.trim().toLowerCase()
    const matchesSearch = !query
      || student.fullName.toLowerCase().includes(query)
      || student.email.toLowerCase().includes(query)
    const matchesDepartment = !department || student.department === department
    return matchesSearch && matchesDepartment
  })

  const departmentCount = new Set(students.map((student) => student.department).filter(Boolean)).size

  return (
    <div id="top" className="app-shell">
      <Header />
      {notification && (
        <div className={`notification ${notification.type}`} role={notification.type === 'error' ? 'alert' : 'status'}>
          <span>{notification.message}</span>
          <button type="button" aria-label="Dismiss notification" onClick={() => setNotification(null)}>×</button>
        </div>
      )}

      <main>
        <section id="dashboard" className="welcome">
          <div>
            <p className="eyebrow">Day 19 practical</p>
            <h1>Student Management Dashboard</h1>
            <p>Register students, validate form data, manage records, and persist browser-side demonstration data.</p>
          </div>
          <div className="summary-grid">
            <article className="summary-card"><span>Total Students</span><strong>{students.length}</strong></article>
            <article className="summary-card"><span>Departments</span><strong>{departmentCount}</strong></article>
            <article className="summary-card"><span>Storage</span><strong>Local</strong></article>
          </div>
        </section>

        <section id="basics" className="dashboard-section">
          <div className="section-heading"><p className="eyebrow">Part 1</p><h2>Form Basics</h2></div>
          <FormBasics />
        </section>

        <section id="registration" className="dashboard-section">
          <div className="section-heading">
            <p className="eyebrow">{editingStudent ? 'Editing Student' : 'Part 2'}</p>
            <h2>{editingStudent ? `Edit ${editingStudent.fullName}` : 'Student Registration Form'}</h2>
          </div>
          <div className="content-card">
            <StudentRegistrationForm
              key={editingStudent?.studentId || 'new-registration'}
              onSubmit={handleStudentSubmit}
              editingStudent={editingStudent}
              onCancelEdit={() => setEditingStudent(null)}
            />
          </div>
        </section>

        <section id="playground" className="dashboard-section">
          <div className="section-heading"><p className="eyebrow">Part 6</p><h2>Form Validation Playground</h2></div>
          <FormValidationPlayground />
        </section>

        <section id="students" className="dashboard-section">
          <div className="section-heading table-heading">
            <div>
              <p className="eyebrow">Part 7</p>
              <h2>Student Records</h2>
            </div>
            <button type="button" className="danger-button" onClick={handleClearAll}>Clear All Records</button>
          </div>
          <div className="content-card">
            <p className="storage-note">One sample student is included for a new browser. Student records are demonstration data stored in localStorage; passwords are never persisted.</p>
            <DynamicStudentForm
              students={filteredStudents}
              onEdit={handleEdit}
              onDelete={handleDelete}
              search={search}
              onSearch={setSearch}
              department={department}
              onDepartmentChange={setDepartment}
            />
          </div>
        </section>
      </main>
      <Footer />
    </div>
  )
}
