import { Student } from "./07-student-class";

const students: Student[] = [
  new Student(2301, "Tharun", "tharun@example.com", "CSE", "Full Stack"),
  new Student(2302, "Asha", "asha@example.com", "ECE", "VLSI"),
  new Student(2303, "Meera", "meera@example.com", "CSE", "Data Science"),
];

function displayAllStudents(): void {
  students.forEach((student) => student.displayDetails());
}

function searchById(id: number): Student | undefined {
  return students.find((student) => student.studentId === id);
}

function filterByDepartment(department: string): Student[] {
  return students.filter((student) => student.department === department);
}

console.log("Student Array Exercise");
displayAllStudents();
console.log("Search result:", searchById(2302)?.studentName);
console.log("CSE students:", filterByDepartment("CSE").map((s) => s.studentName));
console.log(`Total students: ${students.length}`);
