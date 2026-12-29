import { useState } from 'react'
import FormCheckbox from '../components/FormCheckbox'
import FormInput from '../components/FormInput'
import FormSelect from '../components/FormSelect'
import { validateStudent } from '../utils/formValidation'

export default function FormValidationPlayground() {
  const [values, setValues] = useState({
    fullName: '',
    email: '',
    phone: '',
    password: '',
    confirmPassword: '',
    department: '',
  })
  const [accepted, setAccepted] = useState(false)
  const [errors, setErrors] = useState({})

  const handleChange = (event) => {
    const { name, value } = event.target
    const nextValues = { ...values, [name]: value }
    setValues(nextValues)
    setAccepted(false)
    setErrors(validateStudent({
      studentId: 'PLAYGROUND',
      dateOfBirth: '2000-01-01',
      gender: 'Other',
      course: 'B.Tech',
      year: '1st Year',
      address: 'Demo',
      ...nextValues,
    }))
  }

  const handleSubmit = (event) => {
    event.preventDefault()
    const nextErrors = validateStudent({
      studentId: 'PLAYGROUND',
      dateOfBirth: '2000-01-01',
      gender: 'Other',
      course: 'B.Tech',
      year: '1st Year',
      address: 'Demo',
      ...values,
    })
    if (!values.consent) nextErrors.consent = 'Checkbox confirmation is required.'
    setErrors(nextErrors)
    setAccepted(Object.keys(nextErrors).length === 0)
  }

  return (
    <form className="demo-card playground" onSubmit={handleSubmit} noValidate>
      {accepted && <div className="notice success-notice">All playground fields passed validation.</div>}
      <div className="form-grid compact-grid">
        <FormInput label="Full Name" name="fullName" value={values.fullName} onChange={handleChange} error={errors.fullName} required />
        <FormInput label="Email" name="email" type="email" value={values.email} onChange={handleChange} error={errors.email} required />
        <FormInput label="Phone" name="phone" type="tel" value={values.phone} onChange={handleChange} error={errors.phone} required />
        <FormSelect label="Department" name="department" value={values.department} onChange={handleChange} options={['Computer Science', 'Electronics', 'Mechanical']} error={errors.department} required />
        <FormInput label="Password" name="password" type="password" value={values.password} onChange={handleChange} error={errors.password} required />
        <FormInput label="Confirm Password" name="confirmPassword" type="password" value={values.confirmPassword} onChange={handleChange} error={errors.confirmPassword} required />
      </div>
      <FormCheckbox
        label="I confirm that the information is correct"
        name="consent"
        checked={values.consent || false}
        onChange={(event) => {
          setValues((current) => ({ ...current, consent: event.target.checked }))
          setErrors((current) => ({ ...current, consent: event.target.checked ? undefined : 'Checkbox confirmation is required.' }))
          setAccepted(false)
        }}
        error={errors.consent}
        required
      />
      <div className="form-actions">
        <button type="submit" className="primary-button">Validate Submission</button>
      </div>
    </form>
  )
}
