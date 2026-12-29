import FormError from './FormError'

export default function FormCheckbox({ label, name, checked, onChange, error, required, disabled }) {
  return (
    <div className="form-field checkbox-field">
      <label className="option-label">
        <input
          type="checkbox"
          name={name}
          checked={checked}
          onChange={onChange}
          required={required}
          disabled={disabled}
        />
        {label} {required && <span className="required">*</span>}
      </label>
      <FormError>{error}</FormError>
    </div>
  )
}
