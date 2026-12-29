"use strict";
class RegisteredStudent {
    studentId;
    studentName;
    email;
    department;
    constructor(studentId, studentName, email, department) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.email = email;
        this.department = department;
    }
    displayProfile() {
        return `${this.studentName} (${this.studentId}) - ${this.department}`;
    }
}
const studentObject = {
    studentId: 2304,
    studentName: "Ravi",
    email: "ravi@example.com",
    department: "ECE",
    displayProfile() {
        return `${this.studentName} studies in ${this.department}`;
    },
};
console.log("Interfaces Exercise");
const registered = new RegisteredStudent(2305, "Asha", "asha@example.com", "CSE");
console.log(registered.displayProfile());
console.log(studentObject.displayProfile());
