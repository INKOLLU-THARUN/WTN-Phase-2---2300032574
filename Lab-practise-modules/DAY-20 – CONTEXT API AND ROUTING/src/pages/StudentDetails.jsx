import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { useStudents } from '../context/StudentContext.jsx'

export default function StudentDetails() {
  const { id } = useParams()
  const { students, updateStudent, deleteStudent } = useStudents()
  const navigate = useNavigate()
  const student = students.find((item) => item.id === id)
  const [editing, setEditing] = useState(false)
  const [form, setForm] = useState(student ? { ...student } : null)

  if (!student) {
    return <div className="page"><div className="panel"><h1>Student not found</h1><Link className="button" to="/students">Back to Students</Link></div></div>
  }

  const save = (event) => {
    event.preventDefault()
    updateStudent(id, form)
    setEditing(false)
  }

  const remove = () => {
    if (window.confirm(`Delete ${student.name}?`)) {
      deleteStudent(id)
      navigate('/students')
    }
  }

  return (
    <div className="page narrow-page">
      <p className="eyebrow">Student ID: {id}</p>
      <div className="page-heading">
        <h1>Student Details</h1>
        <div className="button-row">
          <button className="button secondary" type="button" onClick={() => { setForm({ ...student }); setEditing((value) => !value) }}>{editing ? 'Cancel' : 'Edit'}</button>
          <button className="button danger" type="button" onClick={remove}>Delete</button>
        </div>
      </div>
      {editing ? (
        <form className="form-panel" onSubmit={save}>
          <label>Name<input value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} required /></label>
          <label>Email<input type="email" value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} required /></label>
          <label>Department<input value={form.department} onChange={(event) => setForm({ ...form, department: event.target.value })} required /></label>
          <label>Course<input value={form.course} onChange={(event) => setForm({ ...form, course: event.target.value })} required /></label>
          <label>Status<select value={form.status} onChange={(event) => setForm({ ...form, status: event.target.value })}><option>Active</option><option>Inactive</option></select></label>
          <button className="button" type="submit">Save Changes</button>
        </form>
      ) : (
        <dl className="details-grid">
          <div><dt>Name</dt><dd>{student.name}</dd></div>
          <div><dt>Email</dt><dd>{student.email}</dd></div>
          <div><dt>Department</dt><dd>{student.department}</dd></div>
          <div><dt>Course</dt><dd>{student.course}</dd></div>
          <div><dt>Status</dt><dd>{student.status}</dd></div>
        </dl>
      )}
    </div>
  )
}
