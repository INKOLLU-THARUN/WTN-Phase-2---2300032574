# Understanding JSX

JSX is a JavaScript syntax extension used to describe React UI.

## Expressions

```jsx
const name = 'Aarav'
const greeting = <h1>Hello, {name}</h1>
```

## Attributes

Use `className` instead of `class`:

```jsx
<article className="student-card">Student</article>
```

## Conditional Rendering

```jsx
{students.length > 0
  ? <StudentList students={students} />
  : <p>No students available.</p>}
```

## Lists and Keys

```jsx
students.map((student) => (
  <StudentCard key={student.id} student={student} />
))
```

## Fragments

Fragments group elements without adding a wrapper DOM node:

```jsx
<>
  <Header />
  <Home />
  <Footer />
</>
```

The application demonstrates variables, expressions, attributes, conditional rendering, fragments, and array-based list rendering.
