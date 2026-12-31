# DAY-3: Pagination, Relationships, and JPQL

Java 21 / Spring Boot REST API for student pagination, sorting, relationship mapping, and JPQL queries.

## Run

```powershell
mvn spring-boot:run
```

By default, the application uses an in-memory H2 database on port `8183`. To connect to MySQL instead, set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` before starting the application.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/departments` | Create a department with `{"name":"Engineering"}` |
| `GET` | `/departments` | List departments |
| `POST` | `/courses` | Create a course with `{"name":"Databases"}` |
| `GET` | `/courses` | List courses |
| `POST` | `/students` | Create a student, optionally with address and course IDs |
| `GET` | `/students?page=0&size=10&sortBy=name&direction=asc` | Get a page of students; `sortBy` accepts `name`, `marks`, or `id` |
| `GET` | `/students/sort/name` | Sort by name ascending |
| `GET` | `/students/sort/marks` | Sort by marks descending |
| `GET` | `/students/department/{departmentId}?page=0&size=10` | Paginate students in a department |
| `GET` | `/students/search/marks?minimum=80&page=0&size=10` | JPQL query for students meeting a minimum mark |
| `GET` | `/students/{studentId}/details` | JPQL fetch query for student, address, department, and courses |

Example student body:

```json
{
  "studentName": "Asha",
  "email": "asha@example.com",
  "marks": 88.5,
  "departmentId": 1,
  "address": {
    "street": "10 Main Street",
    "city": "Springfield",
    "postalCode": "12345"
  },
  "courseIds": [1, 2]
}
```

## Entity relationships and queries

- `Student` owns a one-to-one `Address` association.
- `Department` has a one-to-many collection of `Student` records; each student references one department.
- `Student` and `Course` use a many-to-many join table named `student_courses`.
- `StudentRepository` contains JPQL filters for department and minimum marks, plus a fetch query for complete student details.

Run the focused repository tests with:

```powershell
mvn test
```
