import { useState } from 'react'
import './StudentForm.css'

const emptyForm = {
  studentId: '',
  name: '',
  email: '',
  phone: '',
  gender: '',
  department: '',
  course: '',
  year: '',
}

export default function StudentForm({ onRegister }) {
  const [form, setForm] = useState(emptyForm)
  const [errors, setErrors] = useState({})
  const [registeredStudent, setRegisteredStudent] = useState(null)

  const handleChange = (event) => {
    const { name, value } = event.target
    setForm((current) => ({ ...current, [name]: value }))
    setErrors((current) => ({ ...current, [name]: '' }))
  }

  const validate = () => {
    const nextErrors = {}
    Object.entries(form).forEach(([key, value]) => {
      if (!value.trim()) nextErrors[key] = 'This field is required.'
    })
    if (form.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
      nextErrors.email = 'Enter a valid email address.'
    }
    if (form.phone && !/^[+]?[\d\s-]{7,15}$/.test(form.phone)) {
      nextErrors.phone = 'Enter a valid phone number.'
    }
    return nextErrors
  }

  const handleSubmit = (event) => {
    event.preventDefault()
    const nextErrors = validate()
    if (Object.keys(nextErrors).length) {
      setErrors(nextErrors)
      setRegisteredStudent(null)
      return
    }

    const student = { ...form, id: Date.now(), status: 'Active' }
    onRegister(student)
    setRegisteredStudent(student)
    setForm(emptyForm)
    setErrors({})
  }

  const resetForm = () => {
    setForm(emptyForm)
    setErrors({})
    setRegisteredStudent(null)
  }

  const fieldError = (name) => errors[name] ? <span className="field-error">{errors[name]}</span> : null

  return (
    <section className="panel registration-panel" id="register">
      <div className="panel-heading">
        <div><span className="eyebrow">Student registration</span><h2>Register a New Student</h2></div>
      </div>
      <form className="student-form" onSubmit={handleSubmit} noValidate>
        <div className="form-grid">
          <label>Student ID<input name="studentId" value={form.studentId} onChange={handleChange} placeholder="STU-1001" />{fieldError('studentId')}</label>
          <label>Full Name<input name="name" value={form.name} onChange={handleChange} placeholder="Full name" />{fieldError('name')}</label>
          <label>Email<input name="email" type="email" value={form.email} onChange={handleChange} placeholder="student@example.com" />{fieldError('email')}</label>
          <label>Phone Number<input name="phone" value={form.phone} onChange={handleChange} placeholder="+91 9876543210" />{fieldError('phone')}</label>
          <label>Gender<select name="gender" value={form.gender} onChange={handleChange}><option value="">Select gender</option><option>Female</option><option>Male</option><option>Other</option></select>{fieldError('gender')}</label>
          <label>Department<select name="department" value={form.department} onChange={handleChange}><option value="">Select department</option><option>Computer Science</option><option>Business</option><option>Engineering</option><option>Arts</option></select>{fieldError('department')}</label>
          <label>Course<select name="course" value={form.course} onChange={handleChange}><option value="">Select course</option><option>B.Tech</option><option>BCA</option><option>MCA</option><option>MBA</option><option>BBA</option></select>{fieldError('course')}</label>
          <label>Year of Study<select name="year" value={form.year} onChange={handleChange}><option value="">Select year</option><option>1</option><option>2</option><option>3</option><option>4</option></select>{fieldError('year')}</label>
        </div>
        <div className="button-row">
          <button type="submit" className="primary-button">Register Student</button>
          <button type="button" className="text-button" onClick={resetForm}>Reset Form</button>
        </div>
      </form>
      {registeredStudent && (
        <div className="success-message" role="status">
          <strong>Registration successful</strong>
          <span>{registeredStudent.name} ({registeredStudent.studentId}) - {registeredStudent.department}</span>
        </div>
      )}
    </section>
  )
}
