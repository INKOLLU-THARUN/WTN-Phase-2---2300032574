import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { StudentService } from '../../services/student.service';
import { Student } from '../../models/student.model';

@Component({
  standalone: true,
  imports: [CommonModule, RouterLink, MatCardModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule],
  templateUrl: './student-detail.component.html',
  styleUrl: './student-detail.component.scss',
})
export class StudentDetailComponent implements OnInit {
  student?: Student;
  loading = true;
  error = '';
  constructor(private readonly route: ActivatedRoute, private readonly service: StudentService) {}
  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isInteger(id) || id <= 0) { this.error = 'Invalid student ID.'; this.loading = false; return; }
    this.service.getStudentById(id).subscribe({
      next: student => { this.student = student; this.loading = false; },
      error: error => { this.error = error.message; this.loading = false; },
    });
  }
}
