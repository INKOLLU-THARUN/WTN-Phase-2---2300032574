function getFullName(firstName: string, lastName: string): string {
  return `${firstName} ${lastName}`;
}

const getStudentStatus = function (marks: number): string {
  return marks >= 40 ? "Passed" : "Failed";
};

const calculatePercentage = (marks: number, total: number = 100): number =>
  (marks / total) * 100;

function describeStudent(name: string, department?: string): string {
  return department
    ? `${name} studies in ${department}`
    : `${name} has not selected a department`;
}

console.log("Functions Exercise");
console.log(getFullName("Tharun", "Kumar"));
console.log(getStudentStatus(88));
console.log(calculatePercentage(92));
console.log(describeStudent("Asha", "CSE"));
