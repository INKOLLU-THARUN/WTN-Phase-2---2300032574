import { Component, OnInit, ViewChild, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatChipsModule } from '@angular/material/chips';
import { MatCardModule } from '@angular/material/card';
import { StudentService } from '../../services/student.service';
import { Student } from '../../models/student.model';
import { DEMO_MODE } from '../../config/api.config';
import { DeleteDialogComponent } from './delete-dialog.component';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, MatTableModule, MatPaginatorModule, MatSortModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule, MatDialogModule, MatChipsModule, MatCardModule],
  templateUrl: './student-list.component.html',
  styleUrl: './student-list.component.scss',
})
export class StudentListComponent implements OnInit {
  dataSource = new MatTableDataSource<Student>([]);
  displayedColumns = ['studentId', 'studentName', 'email', 'department', 'course', 'year', 'status', 'actions'];
  searchText = '';
  department = 'All';
  departments = ['All', 'Computer Science', 'Information Technology', 'Electronics', 'Mechanical', 'Civil'];
  loading = true;
  error = '';
  success = '';
  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;

  constructor(
    private readonly service: StudentService,
    private readonly dialog: MatDialog,
    @Inject(DEMO_MODE) protected readonly demoMode: boolean,
  ) {}

  ngOnInit(): void { this.loadStudents(); }

  loadStudents(): void {
    this.loading = true;
    this.error = '';
    this.service.getStudents().subscribe({
      next: students => {
        this.dataSource.data = students;
        this.dataSource.paginator = this.paginator;
        this.dataSource.sort = this.sort;
        this.dataSource.filterPredicate = (student, filter) => this.matchesFilters(student, filter);
        this.applyFilters();
        this.loading = false;
      },
      error: error => { this.error = error.message; this.loading = false; },
    });
  }

  applyFilters(): void {
    this.dataSource.filter = `${this.searchText.trim().toLowerCase()}|${this.department}`;
  }

  private matchesFilters(student: Student, filter: string): boolean {
    const [search, department] = filter.split('|');
    const departmentMatches = department === 'All' || student.department === department;
    const haystack = [student.studentId, student.studentName, student.email, student.department, student.course].join(' ').toLowerCase();
    return departmentMatches && (!search || haystack.includes(search));
  }

  deleteStudent(student: Student): void {
    const dialogRef = this.dialog.open(DeleteDialogComponent, { width: '420px', data: student });
    dialogRef.afterClosed().subscribe(confirmed => {
      if (!confirmed || student.studentId == null) return;
      this.service.deleteStudent(student.studentId).subscribe({
        next: () => { this.success = `${student.studentName} deleted successfully.`; this.loadStudents(); },
        error: error => { this.error = error.message; },
      });
    });
  }
}
