function Welcome() {
  const title = 'Student Dashboard'

  return (
    <section className="welcome" id="top">
      <div>
        <span className="eyebrow">Academic overview</span>
        <h1>{title}</h1>
        <p>
          Manage student records, monitor academic progress, and keep your
          institution organized from one simple workspace.
        </p>
      </div>
      <button className="cta-button" type="button">
        + Add Student
      </button>
    </section>
  )
}

export default Welcome
