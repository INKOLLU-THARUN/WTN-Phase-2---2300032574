import { Component, Inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { StudentService } from '../../services/student.service';
import { Student } from '../../models/student.model';
import { DEMO_MODE } from '../../config/api.config';

@Component({
  standalone: true,
  imports: [CommonModule, RouterLink, MatCardModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss',
})
export class HomeComponent implements OnInit {
  students: Student[] = [];
  loading = true;
  error = '';
  constructor(private readonly service: StudentService, @Inject(DEMO_MODE) protected readonly demoMode: boolean) {}
  ngOnInit(): void {
    this.service.getStudents().subscribe({
      next: students => { this.students = students; this.loading = false; },
      error: error => { this.error = error.message; this.loading = false; },
    });
  }
  get activeCount(): number { return this.students.filter(s => s.status === 'Active').length; }
  get inactiveCount(): number { return this.students.filter(s => s.status === 'Inactive').length; }
  departments(): string[] { return [...new Set(this.students.map(s => s.department))]; }
  departmentCount(department: string): number { return this.students.filter(s => s.department === department).length; }
}
