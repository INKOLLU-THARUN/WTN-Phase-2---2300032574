"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const courses = ["JavaScript", "TypeScript", "Angular", "Node.js"];
console.log("Loops Exercise");
for (let i = 0; i < courses.length; i++) {
    console.log(`for: ${i + 1}. ${courses[i]}`);
}
let index = 0;
while (index < courses.length) {
    console.log(`while: ${courses[index]}`);
    index++;
}
index = 0;
do {
    console.log(`do-while: ${courses[index]}`);
    index++;
} while (index < courses.length);
for (const course of courses) {
    console.log(`for-of: ${course}`);
}
const student = { id: 2301, name: "Tharun", department: "CSE" };
for (const key in student) {
    console.log(`for-in: ${key} = ${student[key]}`);
}
