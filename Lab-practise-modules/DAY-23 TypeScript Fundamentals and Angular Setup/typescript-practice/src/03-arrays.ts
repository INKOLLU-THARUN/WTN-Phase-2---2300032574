const studentNames: string[] = ["Asha", "Ravi", "Meera"];

studentNames.push("Tharun");
const removedStudent = studentNames.pop();

console.log("Arrays Exercise");
console.log("All students:", studentNames);
console.log("Removed student:", removedStudent);
console.log("First student:", studentNames[0]);

studentNames.forEach((name, index) => console.log(`${index + 1}. ${name}`));

const uppercaseNames = studentNames.map((name) => name.toUpperCase());
const namesStartingWithA = studentNames.filter((name) => name.startsWith("A"));
const foundStudent = studentNames.find((name) => name === "Meera");

console.log({ uppercaseNames, namesStartingWithA, foundStudent });
