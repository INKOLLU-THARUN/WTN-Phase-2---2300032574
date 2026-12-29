import Welcome from '../components/Welcome'
import StudentList from '../components/StudentList'

const students = [
  { id: 'STU-001', name: 'Aarav Sharma', email: 'aarav.sharma@example.com', department: 'Computer Science', course: 'B.Tech CSE' },
  { id: 'STU-002', name: 'Diya Reddy', email: 'diya.reddy@example.com', department: 'Business Administration', course: 'MBA' },
  { id: 'STU-003', name: 'Arjun Patel', email: 'arjun.patel@example.com', department: 'Electronics', course: 'B.E. ECE' },
  { id: 'STU-004', name: 'Meera Nair', email: 'meera.nair@example.com', department: 'Data Science', course: 'M.Sc. DS' },
  { id: 'STU-005', name: 'Kabir Singh', email: 'kabir.singh@example.com', department: 'Mechanical', course: 'B.E. ME' },
  { id: 'STU-006', name: 'Ananya Rao', email: 'ananya.rao@example.com', department: 'Information Technology', course: 'B.Tech IT' },
]

const summaryCards = [
  { icon: '👨‍🎓', value: students.length, label: 'Total Students' },
  { icon: '📚', value: 12, label: 'Total Courses' },
  { icon: '✓', value: students.length - 1, label: 'Active Students' },
  { icon: '🏛', value: 6, label: 'Departments' },
]

function Home() {
  return (
    <main className="main-content">
      <div className="dashboard-shell">
        <Welcome />
        <section className="summary-grid" aria-label="Student statistics">
          {summaryCards.map((card) => (
            <article className="summary-card" key={card.label}>
              <div className="summary-icon" aria-hidden="true">{card.icon}</div>
              <div>
                <strong>{card.value}</strong>
                <span>{card.label}</span>
              </div>
            </article>
          ))}
        </section>
        {students.length > 0 ? (
          <StudentList students={students} />
        ) : (
          <p>No student records are available.</p>
        )}
      </div>
    </main>
  )
}

export default Home
