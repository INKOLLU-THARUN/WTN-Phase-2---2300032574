import { useState } from 'react'
import FormCheckbox from './FormCheckbox'
import FormInput from './FormInput'
import FormRadioGroup from './FormRadioGroup'
import FormSelect from './FormSelect'
import FormTextarea from './FormTextarea'

const initialValues = {
  name: '',
  email: '',
  age: '',
  password: '',
  message: '',
  department: '',
  gender: '',
  newsletter: false,
}

export default function FormBasics() {
  const [values, setValues] = useState(initialValues)
  const [submitted, setSubmitted] = useState(null)

  const handleChange = (event) => {
    const { name, type, checked, value } = event.target
    setValues((current) => ({ ...current, [name]: type === 'checkbox' ? checked : value }))
  }

  const handleSubmit = (event) => {
    event.preventDefault()
    setSubmitted(values)
  }

  const reset = () => {
    setValues(initialValues)
    setSubmitted(null)
  }

  return (
    <div className="demo-card">
      <form onSubmit={handleSubmit}>
        <div className="form-grid compact-grid">
          <FormInput label="Text input" name="name" value={values.name} onChange={handleChange} placeholder="Name" />
          <FormInput label="Email input" name="email" type="email" value={values.email} onChange={handleChange} placeholder="name@example.com" />
          <FormInput label="Number input" name="age" type="number" value={values.age} onChange={handleChange} placeholder="Age" />
          <FormInput label="Password input" name="password" type="password" value={values.password} onChange={handleChange} placeholder="Password" />
          <FormTextarea label="Textarea" name="message" value={values.message} onChange={handleChange} placeholder="Enter a message" />
          <FormSelect label="Department" name="department" value={values.department} onChange={handleChange} options={['Computer Science', 'Electronics', 'Mechanical']} />
          <FormRadioGroup label="Gender" name="gender" value={values.gender} onChange={handleChange} options={['Male', 'Female', 'Other']} />
          <FormCheckbox label="Subscribe to the newsletter" name="newsletter" checked={values.newsletter} onChange={handleChange} />
        </div>
        <div className="form-actions">
          <button type="button" className="secondary-button" onClick={reset}>Reset</button>
          <button type="submit" className="primary-button">Submit</button>
        </div>
      </form>
      {submitted && (
        <pre className="submitted-values">{JSON.stringify(submitted, null, 2)}</pre>
      )}
    </div>
  )
}
