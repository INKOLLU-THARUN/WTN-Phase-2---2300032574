import { useState } from 'react'
import './App.css'
import Header from './components/Header'
import Footer from './components/Footer'
import StudentCard from './components/StudentCard'
import StudentDetails from './components/StudentDetails'
import CourseCard from './components/CourseCard'
import DepartmentCard from './components/DepartmentCard'
import Counter from './components/Counter'
import StudentStatus from './components/StudentStatus'
import StudentList from './components/StudentList'
import EventHandling from './components/EventHandling'
import StudentForm from './components/StudentForm'

const initialStudents = [
  { id: 1, studentId: 'STU-1001', name: 'Aarav Sharma', email: 'aarav@example.com', department: 'Computer Science', course: 'B.Tech', year: '3', status: 'Active' },
  { id: 2, studentId: 'STU-1002', name: 'Meera Patel', email: 'meera@example.com', department: 'Business', course: 'MBA', year: '2', status: 'Active' },
  { id: 3, studentId: 'STU-1003', name: 'Rohan Verma', email: 'rohan@example.com', department: 'Engineering', course: 'B.Tech', year: '4', status: 'Inactive' },
]

function App() {
  const [students, setStudents] = useState(initialStudents)
  const [selectedStudent, setSelectedStudent] = useState(initialStudents[0])

  const registerStudent = (student) => {
    setStudents((current) => [student, ...current])
    setSelectedStudent(student)
  }

  const removeStudent = (id) => {
    const remaining = students.filter((student) => student.id !== id)
    setStudents(remaining)
    if (selectedStudent?.id === id) setSelectedStudent(remaining[0] ?? null)
  }

  const toggleStudentStatus = (id) => {
    const updatedStudents = students.map((student) =>
      student.id === id
        ? { ...student, status: student.status === 'Active' ? 'Inactive' : 'Active' }
        : student
    )
    setStudents(updatedStudents)
    if (selectedStudent?.id === id) {
      setSelectedStudent(updatedStudents.find((student) => student.id === id) ?? null)
    }
  }

  const updateStudentName = (id) => {
    const newName = window.prompt('Enter the updated student name:')
    if (!newName?.trim()) return
    const updatedStudents = students.map((student) =>
      student.id === id ? { ...student, name: newName.trim() } : student
    )
    setStudents(updatedStudents)
    if (selectedStudent?.id === id) {
      setSelectedStudent(updatedStudents.find((student) => student.id === id) ?? null)
    }
  }

  return (
    <div id="top">
      <Header />
      <main>
        <section className="welcome" id="dashboard">
          <div>
            <span className="eyebrow">Student management dashboard</span>
            <h1>Welcome back, <span>Alex</span></h1>
            <p>Manage registrations and review demonstration student data.</p>
          </div>
          <div className="summary-grid">
            <article className="summary-card"><span>Total Students</span><strong>{students.length}</strong></article>
            <article className="summary-card"><span>Active</span><strong>{students.filter((student) => student.status === 'Active').length}</strong></article>
            <article className="summary-card"><span>Departments</span><strong>{new Set(students.map((student) => student.department)).size}</strong></article>
          </div>
        </section>

        <section className="dashboard-grid">
          <div className="panel" id="students">
            <div className="panel-heading">
              <div><span className="eyebrow">Directory</span><h2>Student List</h2></div>
              <a className="text-button" href="#register">+ Add Student</a>
            </div>
            <StudentList students={students} onRemove={removeStudent} onToggleStatus={toggleStudentStatus} onUpdateName={updateStudentName} onSelect={setSelectedStudent} />
          </div>
          <StudentDetails student={selectedStudent} />
        </section>

        <section className="props-section">
          <div className="panel-heading"><div><span className="eyebrow">Reusable props components</span><h2>Student and Course Cards</h2></div></div>
          <div className="card-grid">
            {initialStudents.map((student) => <StudentCard key={student.id} name={student.name} department={student.department} course={student.course} year={student.year} status={student.status} />)}
            <CourseCard title="Full Stack Development" code="FSD-201" credits={5} />
          </div>
          <div className="department-grid">
            <DepartmentCard name="Computer Science" count={students.filter((student) => student.department === 'Computer Science').length} />
            <DepartmentCard name="Business" count={students.filter((student) => student.department === 'Business').length} />
            <DepartmentCard name="Engineering" count={students.filter((student) => student.department === 'Engineering').length} />
          </div>
        </section>

        <StudentForm onRegister={registerStudent} />

        <section className="practice-grid" id="practice">
          <Counter />
          <StudentStatus />
          <EventHandling />
        </section>
      </main>
      <Footer />
    </div>
  )
}

export default App
