import MouseTracker from '../components/MouseTracker'

export default function About() {
  return (
    <main className="page">
      <div className="page-heading">
        <span className="eyebrow">Advanced concepts</span>
        <h1>React Component Patterns</h1>
        <p>This page demonstrates HOCs, render props, Context API, and React Router together.</p>
      </div>

      <section className="concept-grid">
        <article><h2>Higher-Order Component</h2><p>withLogger wraps StudentList and CourseList, adds rendering logs, and preserves their props.</p></article>
        <article><h2>Context API</h2><p>AuthContext shares the demo user and login state with navigation and protected routes.</p></article>
        <article><h2>React Router</h2><p>Routes provide client-side page navigation without full browser reloads.</p></article>
      </section>

      <section className="demo-section">
        <h2>MouseTracker Render Props Demo</h2>
        <p>One reusable tracking component supplies mouse coordinates to two different render functions.</p>
        <div className="tracker-grid">
          <MouseTracker render={({ x, y }) => (
            <div className="tracker-text"><strong>Coordinates</strong><span>X: {x}, Y: {y}</span></div>
          )} />
          <MouseTracker render={({ x, y }) => (
            <div
              className="tracker-indicator"
              style={{ transform: `translate(${Math.min(x, 420)}px, ${Math.min(y, 150)}px)` }}
            >
              <span>●</span>
            </div>
          )} />
        </div>
      </section>

      <section className="comparison">
        <h2>Pattern Comparison</h2>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Pattern</th><th>How it shares functionality</th><th>Strength</th><th>Limitation</th></tr></thead>
            <tbody>
              <tr><td>Normal component</td><td>Props and composition</td><td>Simple and explicit</td><td>Repeated logic can be duplicated</td></tr>
              <tr><td>HOC</td><td>Wraps a component and adds behavior</td><td>Reusable cross-cutting logic</td><td>More indirection and prop naming issues</td></tr>
              <tr><td>Render props</td><td>Function prop controls returned UI</td><td>Flexible rendering and data sharing</td><td>Can create nested, harder-to-read code</td></tr>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  )
}
