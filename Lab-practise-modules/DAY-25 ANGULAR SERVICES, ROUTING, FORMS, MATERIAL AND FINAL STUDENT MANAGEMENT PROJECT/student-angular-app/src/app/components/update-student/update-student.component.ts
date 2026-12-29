import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { StudentService } from '../../services/student.service';

@Component({
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule],
  templateUrl: './update-student.component.html',
  styleUrl: './update-student.component.scss',
})
export class UpdateStudentComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly service = inject(StudentService);
  departments = ['Computer Science', 'Information Technology', 'Electronics', 'Mechanical', 'Civil'];
  loading = true;
  success = '';
  error = '';
  studentId = 0;
  form = this.fb.nonNullable.group({
    studentName: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    phone: ['', [Validators.required, Validators.pattern(/^[0-9]{10}$/)]],
    department: ['', Validators.required],
    course: ['', Validators.required],
    year: [1, [Validators.required, Validators.min(1), Validators.max(6)]],
    status: ['Active' as 'Active' | 'Inactive', Validators.required],
  });

  ngOnInit(): void {
    this.studentId = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isInteger(this.studentId) || this.studentId <= 0) { this.error = 'Invalid student ID.'; this.loading = false; return; }
    this.service.getStudentById(this.studentId).subscribe({
      next: student => { this.form.patchValue(student); this.loading = false; },
      error: error => { this.error = error.message; this.loading = false; },
    });
  }

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.service.updateStudent(this.studentId, { ...this.form.getRawValue(), studentId: this.studentId }).subscribe({
      next: student => { this.success = `${student.studentName} updated successfully.`; },
      error: error => { this.error = error.message; },
    });
  }

  cancel(): void { this.router.navigate(['/students', this.studentId]); }
}
