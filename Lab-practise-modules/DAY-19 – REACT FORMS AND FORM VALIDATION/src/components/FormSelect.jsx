import FormError from './FormError'

export default function FormSelect({ label, name, value, onChange, options, error, required, disabled }) {
  return (
    <div className="form-field">
      <label htmlFor={name}>{label} {required && <span className="required">*</span>}</label>
      <select
        id={name}
        name={name}
        value={value}
        onChange={onChange}
        required={required}
        disabled={disabled}
        aria-invalid={Boolean(error)}
      >
        <option value="">Select {label}</option>
        {options.map((option) => (
          <option key={option} value={option}>{option}</option>
        ))}
      </select>
      <FormError>{error}</FormError>
    </div>
  )
}
