import { useState } from 'react'
import { validateStudent } from '../utils/formValidation'
import FormInput from './FormInput'
import FormSelect from './FormSelect'
import FormRadioGroup from './FormRadioGroup'
import FormTextarea from './FormTextarea'

const emptyForm = {
  studentId: '',
  fullName: '',
  email: '',
  phone: '',
  dateOfBirth: '',
  gender: '',
  department: '',
  course: '',
  year: '',
  address: '',
  password: '',
  confirmPassword: '',
}

export default function StudentRegistrationForm({ onSubmit, editingStudent, onCancelEdit }) {
  const [values, setValues] = useState(editingStudent ? { ...emptyForm, ...editingStudent } : emptyForm)
  const [errors, setErrors] = useState({})
  const [success, setSuccess] = useState('')

  const handleChange = (event) => {
    const { name, value } = event.target
    setValues((current) => ({ ...current, [name]: value }))
    setSuccess('')
    if (errors[name]) {
      const next = validateStudent({ ...values, [name]: value }, { requirePassword: !editingStudent })
      setErrors((current) => ({ ...current, [name]: next[name], confirmPassword: next.confirmPassword }))
    }
  }

  const resetForm = () => {
    setValues(emptyForm)
    setErrors({})
    setSuccess('')
    if (editingStudent) onCancelEdit?.()
  }

  const handleSubmit = (event) => {
    event.preventDefault()
    const validationErrors = validateStudent(values, { requirePassword: !editingStudent })
    setErrors(validationErrors)
    if (Object.keys(validationErrors).length > 0) {
      setSuccess('')
      return
    }

    const safeStudent = { ...values }
    delete safeStudent.password
    delete safeStudent.confirmPassword
    const submitted = onSubmit(safeStudent)
    if (submitted !== false) {
      setSuccess(editingStudent ? 'Student information updated successfully.' : 'Student registered successfully.')
      if (!editingStudent) setValues(emptyForm)
    }
  }

  return (
    <form className="student-form" onSubmit={handleSubmit} noValidate>
      {success && <div className="notice success-notice" role="status">{success}</div>}
      {Object.keys(errors).length > 0 && (
        <div className="notice error-notice" role="alert">Please correct the highlighted fields.</div>
      )}

      <div className="form-grid">
        <FormInput label="Student ID" name="studentId" value={values.studentId} onChange={handleChange} error={errors.studentId} required placeholder="STU-1002" />
        <FormInput label="Full Name" name="fullName" value={values.fullName} onChange={handleChange} error={errors.fullName} required placeholder="Student full name" />
        <FormInput label="Email Address" name="email" type="email" value={values.email} onChange={handleChange} error={errors.email} required placeholder="student@example.com" />
        <FormInput label="Phone Number" name="phone" type="tel" value={values.phone} onChange={handleChange} error={errors.phone} required placeholder="9876543210" />
        <FormInput label="Date of Birth" name="dateOfBirth" type="date" value={values.dateOfBirth} onChange={handleChange} error={errors.dateOfBirth} required />
        <FormRadioGroup label="Gender" name="gender" value={values.gender} onChange={handleChange} options={['Male', 'Female', 'Other']} error={errors.gender} required />
        <FormSelect label="Department" name="department" value={values.department} onChange={handleChange} options={['Computer Science', 'Electronics', 'Mechanical', 'Civil', 'Business']} error={errors.department} required />
        <FormSelect label="Course" name="course" value={values.course} onChange={handleChange} options={['B.Tech', 'BCA', 'M.Tech', 'MBA', 'Diploma']} error={errors.course} required />
        <FormSelect label="Year of Study" name="year" value={values.year} onChange={handleChange} options={['1st Year', '2nd Year', '3rd Year', '4th Year']} error={errors.year} required />
        <FormTextarea label="Address" name="address" value={values.address} onChange={handleChange} error={errors.address} required placeholder="Enter the complete address" />
        <FormInput label="Password" name="password" type="password" value={values.password} onChange={handleChange} error={errors.password} required placeholder="Create a strong password" />
        <FormInput label="Confirm Password" name="confirmPassword" type="password" value={values.confirmPassword} onChange={handleChange} error={errors.confirmPassword} required placeholder="Repeat the password" />
      </div>

      <div className="form-actions">
        <button type="button" className="secondary-button" onClick={resetForm}>Clear / Reset</button>
        {editingStudent && (
          <button type="button" className="secondary-button" onClick={onCancelEdit}>Cancel Edit</button>
        )}
        <button type="submit" className="primary-button">
          {editingStudent ? 'Update Student' : 'Submit Registration'}
        </button>
      </div>
    </form>
  )
}
