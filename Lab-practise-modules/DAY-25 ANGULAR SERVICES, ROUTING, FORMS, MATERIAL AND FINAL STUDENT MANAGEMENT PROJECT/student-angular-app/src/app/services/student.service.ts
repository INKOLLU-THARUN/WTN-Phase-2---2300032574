import { HttpClient } from '@angular/common/http';
import { Inject, Injectable, inject } from '@angular/core';
import { Observable, catchError, map, of, throwError } from 'rxjs';
import { API_BASE_URL, DEMO_MODE } from '../config/api.config';
import { Student } from '../models/student.model';

@Injectable({ providedIn: 'root' })
export class StudentService {
  private readonly http = inject(HttpClient);
  private readonly storageKey = 'day25-demo-students';

  constructor(
    @Inject(API_BASE_URL) private readonly apiBaseUrl: string,
    @Inject(DEMO_MODE) private readonly demoMode: boolean,
  ) {}

  getStudents(): Observable<Student[]> {
    if (this.demoMode) return of(this.getDemoStudents());
    return this.http.get<Student[] | { content: Student[] }>(`${this.apiBaseUrl}/api/students`).pipe(
      map((response) => Array.isArray(response) ? response : response.content ?? []),
      catchError((error) => throwError(() => this.apiError(error))),
    );
  }

  getStudentById(id: number): Observable<Student> {
    if (this.demoMode) {
      const student = this.getDemoStudents().find((item) => item.studentId === id);
      return student ? of(student) : throwError(() => new Error('Student not found'));
    }
    return this.http.get<Student>(`${this.apiBaseUrl}/api/students/${id}`).pipe(
      catchError((error) => throwError(() => this.apiError(error))),
    );
  }

  addStudent(student: Student): Observable<Student> {
    if (this.demoMode) {
      const students = this.getDemoStudents();
      const nextId = Math.max(0, ...students.map((item) => item.studentId ?? 0)) + 1;
      const created = { ...student, studentId: nextId, admissionDate: student.admissionDate || new Date().toISOString().slice(0, 10) };
      this.saveDemoStudents([created, ...students]);
      return of(created);
    }
    return this.http.post<Student>(`${this.apiBaseUrl}/api/students`, student).pipe(
      catchError((error) => throwError(() => this.apiError(error))),
    );
  }

  updateStudent(id: number, student: Student): Observable<Student> {
    if (this.demoMode) {
      const students = this.getDemoStudents();
      const index = students.findIndex((item) => item.studentId === id);
      if (index < 0) return throwError(() => new Error('Student not found'));
      const updated = { ...student, studentId: id };
      students[index] = updated;
      this.saveDemoStudents(students);
      return of(updated);
    }
    return this.http.put<Student>(`${this.apiBaseUrl}/api/students/${id}`, student).pipe(
      catchError((error) => throwError(() => this.apiError(error))),
    );
  }

  deleteStudent(id: number): Observable<void> {
    if (this.demoMode) {
      this.saveDemoStudents(this.getDemoStudents().filter((item) => item.studentId !== id));
      return of(void 0);
    }
    return this.http.delete<void>(`${this.apiBaseUrl}/api/students/${id}`).pipe(
      catchError((error) => throwError(() => this.apiError(error))),
    );
  }

  private getDemoStudents(): Student[] {
    const saved = localStorage.getItem(this.storageKey);
    if (saved) return JSON.parse(saved) as Student[];
    return [
      { studentId: 1001, studentName: 'Aarav Sharma', email: 'aarav@example.com', phone: '9876543210', department: 'Computer Science', course: 'B.Tech CSE', year: 3, admissionDate: '2023-08-14', status: 'Active' },
      { studentId: 1002, studentName: 'Meera Rao', email: 'meera@example.com', phone: '9123456780', department: 'Information Technology', course: 'B.Tech IT', year: 2, admissionDate: '2024-07-20', status: 'Active' },
      { studentId: 1003, studentName: 'Rohan Verma', email: 'rohan@example.com', phone: '9988776655', department: 'Electronics', course: 'B.E. ECE', year: 4, admissionDate: '2022-08-10', status: 'Inactive' },
    ];
  }

  private saveDemoStudents(students: Student[]): void {
    localStorage.setItem(this.storageKey, JSON.stringify(students));
  }

  private apiError(error: { status?: number }): Error {
    if (error.status === 0) return new Error('Spring Boot API is unavailable. Start the backend or enable demo mode.');
    return new Error(`Student API request failed${error.status ? ` (HTTP ${error.status})` : ''}.`);
  }
}
