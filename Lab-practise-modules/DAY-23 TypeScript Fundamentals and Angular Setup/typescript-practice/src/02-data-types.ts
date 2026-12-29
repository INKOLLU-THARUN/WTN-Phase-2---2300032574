export {};

const studentCount: number = 120;
const studentName: string = "Tharun";
const isEnrolled: boolean = true;
const marks: number[] = [88, 92, 79];
const studentRecord: [number, string] = [2301, "Tharun"];

enum Department {
  CSE = "Computer Science",
  ECE = "Electronics",
  ME = "Mechanical",
}

const department: Department = Department.CSE;
let flexibleValue: any = "A sample string";
flexibleValue = 42;

let studentData: unknown = "Email pending";
if (typeof studentData === "string") {
  console.log(`Unknown value checked safely: ${studentData}`);
}

function logMessage(message: string): void {
  console.log(message);
}

const missingValue: null = null;
let optionalValue: undefined = undefined;

console.log("Data Types Exercise");
console.log({ studentCount, studentName, isEnrolled, marks, studentRecord, department });
console.log({ flexibleValue, missingValue, optionalValue });
logMessage("void is used for functions that do not return a value.");
