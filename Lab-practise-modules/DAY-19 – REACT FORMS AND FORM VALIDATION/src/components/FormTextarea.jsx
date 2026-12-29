import FormError from './FormError'

export default function FormTextarea({ label, name, value, onChange, error, required, placeholder, disabled }) {
  return (
    <div className="form-field">
      <label htmlFor={name}>{label} {required && <span className="required">*</span>}</label>
      <textarea
        id={name}
        name={name}
        value={value}
        onChange={onChange}
        placeholder={placeholder}
        required={required}
        disabled={disabled}
        aria-invalid={Boolean(error)}
      />
      <FormError>{error}</FormError>
    </div>
  )
}
