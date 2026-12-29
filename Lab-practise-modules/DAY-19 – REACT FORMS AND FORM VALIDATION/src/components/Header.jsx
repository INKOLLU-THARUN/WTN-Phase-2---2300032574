export default function Header() {
  return (
    <header className="site-header">
      <a className="brand" href="#top" aria-label="Student Management home">
        <span className="brand-mark">SM</span>
        <span>Student Management</span>
      </a>
      <nav className="main-nav" aria-label="Primary navigation">
        <a href="#dashboard">Dashboard</a>
        <a href="#registration">Registration</a>
        <a href="#playground">Validation</a>
        <a href="#students">Students</a>
      </nav>
    </header>
  )
}
