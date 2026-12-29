interface StudentProfile {
  studentId: number;
  studentName: string;
  email: string;
  department: string;
  displayProfile(): string;
}

class RegisteredStudent implements StudentProfile {
  constructor(
    public studentId: number,
    public studentName: string,
    public email: string,
    public department: string,
  ) {}

  displayProfile(): string {
    return `${this.studentName} (${this.studentId}) - ${this.department}`;
  }
}

const studentObject: StudentProfile = {
  studentId: 2304,
  studentName: "Ravi",
  email: "ravi@example.com",
  department: "ECE",
  displayProfile() {
    return `${this.studentName} studies in ${this.department}`;
  },
};

console.log("Interfaces Exercise");
const registered = new RegisteredStudent(
  2305,
  "Asha",
  "asha@example.com",
  "CSE",
);
console.log(registered.displayProfile());
console.log(studentObject.displayProfile());
