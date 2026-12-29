import { Component, ViewChild } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Router } from '@angular/router';
import { StudentService } from '../../services/student.service';
import { Student } from '../../models/student.model';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule],
  templateUrl: './add-student.component.html',
  styleUrl: './add-student.component.scss',
})
export class AddStudentComponent {
  @ViewChild('studentForm') studentForm?: NgForm;
  student: Student = { studentName: '', email: '', phone: '', department: '', course: '', year: 1, status: 'Active' };
  departments = ['Computer Science', 'Information Technology', 'Electronics', 'Mechanical', 'Civil'];
  success = '';
  error = '';

  constructor(private readonly service: StudentService, private readonly router: Router) {}

  submit(form: NgForm): void {
    if (form.invalid) { form.control.markAllAsTouched(); return; }
    this.error = '';
    this.service.addStudent(this.student).subscribe({
      next: created => {
        this.success = `Student ${created.studentName} registered successfully.`;
        form.resetForm({ studentName: '', email: '', phone: '', department: '', course: '', year: 1, status: 'Active' });
      },
      error: error => { this.error = error.message; },
    });
  }
}
