import { Component } from '@angular/core';
import { Student } from '../../models/student';
import { ChildComponent } from '../child/child';

@Component({
  selector: 'app-parent',
  standalone: true,
  imports: [ChildComponent],
  templateUrl: './parent.html',
  styleUrl: './parent.css',
})
export class ParentComponent {
  student: Student = {
    id: 101,
    name: 'Ananya Reddy',
    email: 'ananya@example.edu',
    department: 'Computer Science',
    course: 'Angular Development',
    admissionDate: new Date('2024-06-15'),
    fee: 48000,
    marks: 91.4,
    status: 'Active',
  };

  selectedStudent: Student | null = null;

  onStudentSelected(student: Student): void {
    this.selectedStudent = student;
  }
}
