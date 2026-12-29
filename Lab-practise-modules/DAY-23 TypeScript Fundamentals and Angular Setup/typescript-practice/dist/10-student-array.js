"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const _07_student_class_1 = require("./07-student-class");
const students = [
    new _07_student_class_1.Student(2301, "Tharun", "tharun@example.com", "CSE", "Full Stack"),
    new _07_student_class_1.Student(2302, "Asha", "asha@example.com", "ECE", "VLSI"),
    new _07_student_class_1.Student(2303, "Meera", "meera@example.com", "CSE", "Data Science"),
];
function displayAllStudents() {
    students.forEach((student) => student.displayDetails());
}
function searchById(id) {
    return students.find((student) => student.studentId === id);
}
function filterByDepartment(department) {
    return students.filter((student) => student.department === department);
}
console.log("Student Array Exercise");
displayAllStudents();
console.log("Search result:", searchById(2302)?.studentName);
console.log("CSE students:", filterByDepartment("CSE").map((s) => s.studentName));
console.log(`Total students: ${students.length}`);
