function Header() {
  return (
    <header className="app-header">
      <a className="brand" href="#top" aria-label="Student Management System home">
        <span className="brand-mark" aria-hidden="true">SM</span>
        <span>Student Management</span>
      </a>
      <nav className="nav-links" aria-label="Primary navigation">
        <a className="active" href="#top">Home</a>
        <a href="#students">Students</a>
        <a href="#about">About</a>
      </nav>
    </header>
  )
}

export default Header
