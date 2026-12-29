import FormError from './FormError'

export default function FormRadioGroup({ label, name, value, onChange, options, error, required }) {
  return (
    <fieldset className="form-field">
      <legend>{label} {required && <span className="required">*</span>}</legend>
      <div className="option-row">
        {options.map((option) => (
          <label className="option-label" key={option}>
            <input
              type="radio"
              name={name}
              value={option}
              checked={value === option}
              onChange={onChange}
            />
            {option}
          </label>
        ))}
      </div>
      <FormError>{error}</FormError>
    </fieldset>
  )
}
