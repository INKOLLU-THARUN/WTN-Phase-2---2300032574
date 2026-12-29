export const validateStudent = (values, options = {}) => {
  const requirePassword = options.requirePassword !== false
  const errors = {}

  if (!values.studentId?.trim()) errors.studentId = 'Student ID is required.'
  if (!values.fullName?.trim()) {
    errors.fullName = 'Full name is required.'
  } else if (values.fullName.trim().length < 2) {
    errors.fullName = 'Name must contain at least two characters.'
  } else if (!/^[A-Za-z][A-Za-z .'-]*$/.test(values.fullName.trim())) {
    errors.fullName = 'Use alphabetic characters and reasonable separators only.'
  }

  if (!values.email?.trim()) {
    errors.email = 'Email address is required.'
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(values.email.trim())) {
    errors.email = 'Enter a valid email address.'
  }

  if (!/^([6-9]\d{9}|[+]91[ -]?[6-9]\d{9})$/.test(values.phone?.trim() || '')) {
    errors.phone = 'Enter a valid Indian mobile number.'
  }

  if (!values.dateOfBirth) {
    errors.dateOfBirth = 'Date of birth is required.'
  } else if (new Date(`${values.dateOfBirth}T00:00:00`) > new Date()) {
    errors.dateOfBirth = 'Date of birth cannot be in the future.'
  }

  if (!values.gender) errors.gender = 'Select a gender.'
  if (!values.department) errors.department = 'Select a department.'
  if (!values.course) errors.course = 'Select a course.'
  if (!values.year) errors.year = 'Select a year of study.'

  if (!values.address?.trim()) errors.address = 'Address is required.'

  if (requirePassword && !values.password) {
    errors.password = 'Password is required.'
  } else if (requirePassword && (
    values.password.length < 8 ||
    !/[A-Z]/.test(values.password) ||
    !/[a-z]/.test(values.password) ||
    !/\d/.test(values.password) ||
    !/[^A-Za-z0-9]/.test(values.password)
  )) {
    errors.password = 'Use 8+ characters with uppercase, lowercase, number, and special character.'
  }

  if (requirePassword && !values.confirmPassword) {
    errors.confirmPassword = 'Confirm your password.'
  } else if (requirePassword && values.confirmPassword !== values.password) {
    errors.confirmPassword = 'Passwords do not match.'
  }

  return errors
}
