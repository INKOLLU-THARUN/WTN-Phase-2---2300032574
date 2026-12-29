export class Student {
  constructor(
    public studentId: number,
    public studentName: string,
    public email: string,
    public department: string,
    public course: string,
  ) {}

  displayDetails(): void {
    console.log(
      `Student ${this.studentId}: ${this.studentName}, ${this.email}, ${this.department}, ${this.course}`,
    );
  }

  updateDetails(
    studentName: string,
    email: string,
    department: string,
    course: string,
  ): void {
    this.studentName = studentName;
    this.email = email;
    this.department = department;
    this.course = course;
  }
}

const studentOne = new Student(
  2301,
  "Tharun",
  "tharun@example.com",
  "CSE",
  "Full Stack",
);
const studentTwo = new Student(
  2302,
  "Asha",
  "asha@example.com",
  "ECE",
  "VLSI",
);

console.log("Student Class Exercise");
studentOne.displayDetails();
studentTwo.displayDetails();
studentOne.updateDetails(
  "Tharun Kumar",
  "tharun.kumar@example.com",
  "CSE",
  "Angular",
);
console.log("After update:");
studentOne.displayDetails();
