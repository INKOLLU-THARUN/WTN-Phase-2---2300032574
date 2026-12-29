export default function FormError({ children }) {
  return children ? <span className="form-error" role="alert">{children}</span> : null
}
