import FormError from './FormError'

export default function FormInput({
  label,
  name,
  value,
  onChange,
  error,
  required,
  type = 'text',
  placeholder,
  disabled,
  min,
  max,
}) {
  return (
    <div className="form-field">
      <label htmlFor={name}>
        {label} {required && <span className="required">*</span>}
      </label>
      <input
        id={name}
        name={name}
        type={type}
        value={value}
        onChange={onChange}
        placeholder={placeholder}
        required={required}
        disabled={disabled}
        min={min}
        max={max}
        aria-invalid={Boolean(error)}
      />
      <FormError>{error}</FormError>
    </div>
  )
}
