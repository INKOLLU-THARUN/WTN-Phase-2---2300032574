"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const marks = 78;
console.log("Conditions Exercise");
if (marks >= 90) {
    console.log("Grade: A");
}
else if (marks >= 75) {
    console.log("Grade: B");
}
else if (marks >= 60) {
    console.log("Grade: C");
}
else {
    console.log("Grade: Needs improvement");
}
const passed = marks >= 40 ? "Passed" : "Failed";
console.log(`Ternary result: ${passed}`);
const grade = "B";
switch (grade) {
    case "A":
        console.log("Excellent result");
        break;
    case "B":
        console.log("Good result");
        break;
    default:
        console.log("Review required");
}
