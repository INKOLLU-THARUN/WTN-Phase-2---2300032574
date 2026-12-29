import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { StudentService } from './student.service';
import { API_BASE_URL, DEMO_MODE } from '../config/api.config';
import { Student } from '../models/student.model';

describe('StudentService', () => {
  let service: StudentService;
  let http: HttpTestingController;
  const student: Student = {
    studentId: 1,
    studentName: 'Test Student',
    email: 'test@example.com',
    phone: '9876543210',
    department: 'Computer Science',
    course: 'B.Tech CSE',
    year: 2,
    status: 'Active',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: API_BASE_URL, useValue: 'http://localhost:8080' },
        { provide: DEMO_MODE, useValue: false },
        StudentService,
      ],
    });
    service = TestBed.inject(StudentService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('gets all students', () => {
    service.getStudents().subscribe(result => expect(result).toEqual([student]));
    http.expectOne('http://localhost:8080/api/students').flush([student]);
  });

  it('gets, adds, updates and deletes a student', () => {
    service.getStudentById(1).subscribe(result => expect(result).toEqual(student));
    http.expectOne('http://localhost:8080/api/students/1').flush(student);

    service.addStudent(student).subscribe(result => expect(result).toEqual(student));
    const post = http.expectOne('http://localhost:8080/api/students');
    expect(post.request.method).toBe('POST');
    post.flush(student);

    service.updateStudent(1, student).subscribe(result => expect(result).toEqual(student));
    const put = http.expectOne('http://localhost:8080/api/students/1');
    expect(put.request.method).toBe('PUT');
    put.flush(student);

    service.deleteStudent(1).subscribe();
    const del = http.expectOne('http://localhost:8080/api/students/1');
    expect(del.request.method).toBe('DELETE');
    del.flush(null);
  });
});
