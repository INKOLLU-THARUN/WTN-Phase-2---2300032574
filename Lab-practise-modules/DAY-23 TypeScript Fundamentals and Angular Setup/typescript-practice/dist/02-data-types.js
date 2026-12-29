"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const studentCount = 120;
const studentName = "Tharun";
const isEnrolled = true;
const marks = [88, 92, 79];
const studentRecord = [2301, "Tharun"];
var Department;
(function (Department) {
    Department["CSE"] = "Computer Science";
    Department["ECE"] = "Electronics";
    Department["ME"] = "Mechanical";
})(Department || (Department = {}));
const department = Department.CSE;
let flexibleValue = "A sample string";
flexibleValue = 42;
let studentData = "Email pending";
if (typeof studentData === "string") {
    console.log(`Unknown value checked safely: ${studentData}`);
}
function logMessage(message) {
    console.log(message);
}
const missingValue = null;
let optionalValue = undefined;
console.log("Data Types Exercise");
console.log({ studentCount, studentName, isEnrolled, marks, studentRecord, department });
console.log({ flexibleValue, missingValue, optionalValue });
logMessage("void is used for functions that do not return a value.");
