import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Student } from '../../models/student';
import { StudentCardComponent } from '../student-card/student-card';

@Component({
  selector: 'app-student-list',
  standalone: true,
  imports: [CommonModule, FormsModule, StudentCardComponent],
  templateUrl: './student-list.html',
  styleUrl: './student-list.css',
})
export class StudentListComponent {
  selectedDepartment = 'All Departments';
  selectedStudent: Student | null = null;

  students: Student[] = [
    { id: 101, name: 'Ananya Reddy', email: 'ananya@example.edu', department: 'Computer Science', course: 'Angular Development', admissionDate: new Date('2024-06-15'), fee: 48000, marks: 91.4, status: 'Active' },
    { id: 102, name: 'Rohan Kumar', email: 'rohan@example.edu', department: 'Computer Science', course: 'Full Stack Java', admissionDate: new Date('2023-08-10'), fee: 52000, marks: 84.2, status: 'Graduated' },
    { id: 103, name: 'Meera Sharma', email: 'meera@example.edu', department: 'Electronics', course: 'Embedded Systems', admissionDate: new Date('2024-01-20'), fee: 45000, marks: 78.8, status: 'Active' },
    { id: 104, name: 'Arjun Patel', email: 'arjun@example.edu', department: 'Mechanical', course: 'CAD Engineering', admissionDate: new Date('2022-07-01'), fee: 41000, marks: 72.5, status: 'Inactive' },
    { id: 105, name: 'Sara Khan', email: 'sara@example.edu', department: 'Electronics', course: 'VLSI Design', admissionDate: new Date('2023-11-12'), fee: 46500, marks: 88.1, status: 'Active' },
    { id: 106, name: 'Vikram Nair', email: 'vikram@example.edu', department: 'Mechanical', course: 'Thermal Systems', admissionDate: new Date('2021-09-05'), fee: 40000, marks: 69.6, status: 'Graduated' },
  ];

  get departments(): string[] {
    return [...new Set(this.students.map((student) => student.department))];
  }

  get filteredStudents(): Student[] {
    if (this.selectedDepartment === 'All Departments') {
      return this.students;
    }
    return this.students.filter((student) => student.department === this.selectedDepartment);
  }

  selectStudent(student: Student): void {
    this.selectedStudent = student;
  }

  statusClass(status: Student['status']): Record<string, boolean> {
    return {
      'status-active': status === 'Active',
      'status-inactive': status === 'Inactive',
      'status-graduated': status === 'Graduated',
    };
  }
}
