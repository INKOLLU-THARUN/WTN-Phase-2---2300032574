export default function Header() {
  return (
    <header className="site-header">
      <a className="brand" href="#top" aria-label="Student Dashboard home">
        <span className="brand-mark">S</span>
        <span>Student Portal</span>
      </a>
      <nav className="main-nav" aria-label="Dashboard sections">
        <a href="#overview">Overview</a>
        <a href="#refs">Refs</a>
        <a href="#lifecycle">Lifecycle</a>
        <a href="#effects">useEffect</a>
        <a href="#api">API</a>
      </nav>
    </header>
  )
}
