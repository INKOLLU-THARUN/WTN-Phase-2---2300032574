"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
class Person {
    name;
    email;
    constructor(name, email) {
        this.name = name;
        this.email = email;
    }
    introduce() {
        return `My name is ${this.name}.`;
    }
}
class CollegeStudent extends Person {
    studentId;
    department;
    constructor(name, email, studentId, department) {
        super(name, email);
        this.studentId = studentId;
        this.department = department;
    }
    introduce() {
        return `${super.introduce()} I am student ${this.studentId} in ${this.department}.`;
    }
}
console.log("Inheritance Exercise");
const student = new CollegeStudent("Meera", "meera@example.com", 2303, "CSE");
console.log(student.introduce());
console.log(`Email inherited in object: ${student.email}`);
