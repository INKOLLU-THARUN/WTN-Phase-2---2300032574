"use strict";
function getFullName(firstName, lastName) {
    return `${firstName} ${lastName}`;
}
const getStudentStatus = function (marks) {
    return marks >= 40 ? "Passed" : "Failed";
};
const calculatePercentage = (marks, total = 100) => (marks / total) * 100;
function describeStudent(name, department) {
    return department
        ? `${name} studies in ${department}`
        : `${name} has not selected a department`;
}
console.log("Functions Exercise");
console.log(getFullName("Tharun", "Kumar"));
console.log(getStudentStatus(88));
console.log(calculatePercentage(92));
console.log(describeStudent("Asha", "CSE"));
