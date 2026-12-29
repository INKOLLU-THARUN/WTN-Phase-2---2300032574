function Footer() {
  const year = 2026

  return (
    <footer className="app-footer" id="about">
      <div>Student Management System © {year}</div>
      <div className="footer-links">
        <a href="#top">Privacy</a>
        <a href="#top">Support</a>
      </div>
    </footer>
  )
}

export default Footer
