export default function Header() {
  return (
    <header className="topbar">
      <a className="brand" href="#top" aria-label="Student Hub home">
        <span className="brand-mark">SH</span>
        <span>Student Hub</span>
      </a>
      <nav className="nav-links" aria-label="Dashboard navigation">
        <a href="#dashboard">Dashboard</a>
        <a href="#students">Students</a>
        <a href="#register">Register</a>
        <a href="#practice">Practice</a>
      </nav>
    </header>
  )
}
