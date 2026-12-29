import { useStudents as useStudentContext } from '../context/StudentContext.jsx'

export default function useStudents() {
  return useStudentContext()
}
