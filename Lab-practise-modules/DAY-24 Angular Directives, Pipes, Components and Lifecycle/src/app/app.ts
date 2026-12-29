import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Student, StudentStatus } from './models/student';
import { LifecycleDemoComponent } from './components/lifecycle-demo/lifecycle-demo';
import { ParentComponent } from './components/parent/parent';
import { StudentListComponent } from './components/student-list/student-list';

@Component({
  imports: [CommonModule, FormsModule, StudentListComponent, ParentComponent, LifecycleDemoComponent],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  title = 'Day-24 Angular Lab';
  lifecycleVisible = true;
  showStudentInfo = true;
  selectedStatus: StudentStatus = 'Active';
  fontSize = 16;

  students: Student[] = [
    { id: 101, name: 'Ananya Reddy', email: 'ananya@example.edu', department: 'Computer Science', course: 'Angular Development', admissionDate: new Date('2024-06-15'), fee: 48000, marks: 91.4, status: 'Active' },
    { id: 102, name: 'Rohan Kumar', email: 'rohan@example.edu', department: 'Computer Science', course: 'Full Stack Java', admissionDate: new Date('2023-08-10'), fee: 52000, marks: 84.2, status: 'Graduated' },
    { id: 103, name: 'Meera Sharma', email: 'meera@example.edu', department: 'Electronics', course: 'Embedded Systems', admissionDate: new Date('2024-01-20'), fee: 45000, marks: 78.8, status: 'Inactive' },
  ];

  lifecycleStudent: Student = { ...this.students[0] };

  statusClass(status: StudentStatus): Record<string, boolean> {
    return {
      'status-active': status === 'Active',
      'status-inactive': status === 'Inactive',
      'status-graduated': status === 'Graduated',
    };
  }

  updateLifecycleStudent(): void {
    const next = this.lifecycleStudent.status === 'Active'
      ? 'Graduated'
      : this.lifecycleStudent.status === 'Graduated'
        ? 'Inactive'
        : 'Active';
    this.lifecycleStudent = {
      ...this.lifecycleStudent,
      name: this.lifecycleStudent.name === 'Ananya Reddy' ? 'Ananya S. Reddy' : 'Ananya Reddy',
      status: next,
      marks: next === 'Graduated' ? 94.5 : 91.4,
    };
  }
}
