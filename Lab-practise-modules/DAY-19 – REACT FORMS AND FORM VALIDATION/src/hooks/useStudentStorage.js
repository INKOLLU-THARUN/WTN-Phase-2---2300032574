import { useEffect, useState } from 'react'

const STORAGE_KEY = 'day19-students'

const sampleStudents = [
  {
    studentId: 'STU-1001',
    fullName: 'Aarav Sharma',
    email: 'aarav.sharma@example.com',
    phone: '9876543210',
    dateOfBirth: '2004-05-12',
    gender: 'Male',
    department: 'Computer Science',
    course: 'B.Tech',
    year: '2nd Year',
    address: 'Hyderabad',
  },
]

export function useStudentStorage() {
  const [students, setStudents] = useState(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY)
      if (!saved) return sampleStudents
      const parsed = JSON.parse(saved)
      return Array.isArray(parsed) ? parsed : sampleStudents
    } catch {
      return sampleStudents
    }
  })

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(students))
    } catch {
      // Storage can be unavailable in privacy modes or when quota is exceeded.
    }
  }, [students])

  const clearStudents = () => setStudents([])

  return { students, setStudents, clearStudents }
}
