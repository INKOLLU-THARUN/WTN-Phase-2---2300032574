import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  imports: [FormsModule],
  selector: 'app-student',
  styleUrl: './student.css',
  templateUrl: './student.html',
})
export class Student {
  student = {
    id: 2301,
    name: 'Tharun Kumar',
    email: 'tharun.kumar@example.com',
    department: 'Computer Science',
    course: 'Full Stack Development',
    year: 3,
  };

  studentImage = '/student-avatar.svg';
  message = '';

  showStudentDetails(): void {
    this.message = `Profile details for ${this.student.name} are visible below.`;
  }

  updateProfile(): void {
    if (!this.student.name.trim() || !this.student.email.trim()) {
      this.message = 'Name and email are required.';
      return;
    }

    if (!this.student.email.includes('@')) {
      this.message = 'Please enter a valid email address.';
      return;
    }

    this.message = 'Profile updated successfully.';
  }

  resetProfile(): void {
    this.student = {
      id: 2301,
      name: 'Tharun Kumar',
      email: 'tharun.kumar@example.com',
      department: 'Computer Science',
      course: 'Full Stack Development',
      year: 3,
    };
    this.message = 'Profile reset to the original sample data.';
  }
}
