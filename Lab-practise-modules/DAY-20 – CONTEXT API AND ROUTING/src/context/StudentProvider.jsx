import { useEffect, useState } from 'react'
import { StudentContext } from './StudentContext.jsx'

const initialStudents = [
  { id: '1', name: 'Aarav Sharma', email: 'aarav@example.com', department: 'Computer Science', course: 'Full Stack Development', status: 'Active' },
  { id: '2', name: 'Diya Reddy', email: 'diya@example.com', department: 'Information Technology', course: 'React Fundamentals', status: 'Active' },
  { id: '3', name: 'Arjun Patel', email: 'arjun@example.com', department: 'Computer Science', course: 'Database Systems', status: 'Inactive' },
]

function readStudents() {
  try {
    const stored = JSON.parse(localStorage.getItem('day20-students') || 'null')
    return Array.isArray(stored) ? stored : initialStudents
  } catch {
    return initialStudents
  }
}

export function StudentProvider({ children }) {
  const [students, setStudents] = useState(readStudents)

  useEffect(() => {
    try {
      localStorage.setItem('day20-students', JSON.stringify(students))
    } catch {
      // Storage can be unavailable in privacy-focused browsers.
    }
  }, [students])

  const addStudent = (student) =>
    setStudents((current) => [...current, { ...student, id: String(Date.now()), status: student.status || 'Active' }])
  const updateStudent = (id, updates) =>
    setStudents((current) => current.map((student) => (student.id === id ? { ...student, ...updates } : student)))
  const deleteStudent = (id) =>
    setStudents((current) => current.filter((student) => student.id !== id))
  const clearStudents = () => setStudents([])

  return (
    <StudentContext.Provider value={{ students, addStudent, updateStudent, deleteStudent, clearStudents }}>
      {children}
    </StudentContext.Provider>
  )
}
