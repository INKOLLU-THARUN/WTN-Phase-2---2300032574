import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { StudentService } from '../../services/student.service';

@Component({
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule],
  templateUrl: './reactive-form.component.html',
  styleUrl: './reactive-form.component.scss',
})
export class ReactiveFormComponent {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(StudentService);
  departments = ['Computer Science', 'Information Technology', 'Electronics', 'Mechanical', 'Civil'];
  success = '';
  error = '';
  form = this.fb.nonNullable.group({
    studentName: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    phone: ['', [Validators.required, Validators.pattern(/^[0-9]{10}$/)]],
    department: ['', Validators.required],
    course: ['', Validators.required],
    year: [1, [Validators.required, Validators.min(1), Validators.max(6)]],
    status: ['Active' as 'Active' | 'Inactive', Validators.required],
  });

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.error = '';
    this.service.addStudent(this.form.getRawValue()).subscribe({
      next: created => { this.success = `Student ${created.studentName} registered using Reactive Forms.`; this.form.reset({ studentName: '', email: '', phone: '', department: '', course: '', year: 1, status: 'Active' }); },
      error: error => { this.error = error.message; },
    });
  }
}
