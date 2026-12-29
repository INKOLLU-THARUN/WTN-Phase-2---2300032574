# Day-23: TypeScript Fundamentals and Angular Setup

## Introduction

This workspace contains practical TypeScript exercises and a complete Angular Student Management System application.

## Folder structure

```text
Day-23-TypeScript-Angular-Setup/
├── typescript-practice/
├── student-angular-app/
├── screenshots/
└── README.md
```

## Learning objectives

- Use TypeScript variables and data types.
- Work with arrays, functions, loops, and conditions.
- Create classes, inheritance hierarchies, and interfaces.
- Create a responsive Angular application.
- Implement standalone components and routing.
- Demonstrate Angular data binding and form interactions.

## TypeScript

The practice project uses local TypeScript and compiles `src/**/*.ts` into `dist/`.

```powershell
cd typescript-practice
npm install
npm run build
npm run exercise:7
npm run exercise:8
npm run exercise:9
npm run exercise:10
```

The exercises cover variables, data types, array methods, functions, loops, conditions, the `Student` class, inheritance, interfaces, and an array of student objects.

## Angular

The application uses Angular 22 standalone components and CSS.

```powershell
cd student-angular-app
npm install
npm start
```

Routes:

- `/home`
- `/student`
- Unknown paths redirect to `/home`

Key Angular concepts demonstrated include interpolation, property binding, event binding, and two-way binding. `FormsModule` is imported in the Student standalone component.

## Testing

```powershell
cd typescript-practice
npm run build

cd ..\student-angular-app
npm run build
npm test
```

## Screenshots

The `screenshots/` folder is ready for genuine manual screenshots. No fake screenshots are included.

## Learning outcomes

You can compile TypeScript, run standalone examples, create Angular components, navigate routes, style responsive pages, and implement interactive Angular forms.
