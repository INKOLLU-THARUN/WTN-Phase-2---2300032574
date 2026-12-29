export {};

class Person {
  constructor(
    public name: string,
    public email: string,
  ) {}

  introduce(): string {
    return `My name is ${this.name}.`;
  }
}

class CollegeStudent extends Person {
  constructor(
    name: string,
    email: string,
    public studentId: number,
    public department: string,
  ) {
    super(name, email);
  }

  override introduce(): string {
    return `${super.introduce()} I am student ${this.studentId} in ${this.department}.`;
  }
}

console.log("Inheritance Exercise");
const student = new CollegeStudent(
  "Meera",
  "meera@example.com",
  2303,
  "CSE",
);
console.log(student.introduce());
console.log(`Email inherited in object: ${student.email}`);
