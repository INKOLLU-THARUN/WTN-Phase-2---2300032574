"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.Student = void 0;
class Student {
    studentId;
    studentName;
    email;
    department;
    course;
    constructor(studentId, studentName, email, department, course) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.email = email;
        this.department = department;
        this.course = course;
    }
    displayDetails() {
        console.log(`Student ${this.studentId}: ${this.studentName}, ${this.email}, ${this.department}, ${this.course}`);
    }
    updateDetails(studentName, email, department, course) {
        this.studentName = studentName;
        this.email = email;
        this.department = department;
        this.course = course;
    }
}
exports.Student = Student;
const studentOne = new Student(2301, "Tharun", "tharun@example.com", "CSE", "Full Stack");
const studentTwo = new Student(2302, "Asha", "asha@example.com", "ECE", "VLSI");
console.log("Student Class Exercise");
studentOne.displayDetails();
studentTwo.displayDetails();
studentOne.updateDetails("Tharun Kumar", "tharun.kumar@example.com", "CSE", "Angular");
console.log("After update:");
studentOne.displayDetails();
