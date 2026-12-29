import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useStudents } from '../context/StudentContext.jsx'

const blankStudent = { name: '', email: '', department: 'Computer Science', course: '', status: 'Active' }

export default function AddStudent() {
  const [form, setForm] = useState(blankStudent)
  const { addStudent } = useStudents()
  const navigate = useNavigate()

  const updateField = (event) => setForm((current) => ({ ...current, [event.target.name]: event.target.value }))
  return (
    <div className="page narrow-page">
      <p className="eyebrow">Student registration</p>
      <h1>Add Student</h1>
      <form className="form-panel" onSubmit={(event) => {
        event.preventDefault()
        if (!form.name.trim() || !form.email.trim() || !form.course.trim()) return
        addStudent(form)
        navigate('/students')
      }}>
        <label>Name<input name="name" value={form.name} onChange={updateField} required /></label>
        <label>Email<input name="email" type="email" value={form.email} onChange={updateField} required /></label>
        <label>Department<select name="department" value={form.department} onChange={updateField}>
          <option>Computer Science</option><option>Information Technology</option><option>Electronics</option><option>Mechanical</option>
        </select></label>
        <label>Course<input name="course" value={form.course} onChange={updateField} required /></label>
        <label>Status<select name="status" value={form.status} onChange={updateField}>
          <option>Active</option><option>Inactive</option>
        </select></label>
        <button className="button" type="submit">Save Student</button>
      </form>
    </div>
  )
}
