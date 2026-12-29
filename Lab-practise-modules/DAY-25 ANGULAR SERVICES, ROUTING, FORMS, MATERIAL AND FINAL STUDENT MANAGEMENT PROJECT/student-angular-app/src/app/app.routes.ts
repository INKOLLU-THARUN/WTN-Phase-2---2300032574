import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home', loadComponent: () => import('./components/home/home.component').then(m => m.HomeComponent) },
  { path: 'students', loadComponent: () => import('./components/student-list/student-list.component').then(m => m.StudentListComponent) },
  { path: 'students/:id', loadComponent: () => import('./components/student-detail/student-detail.component').then(m => m.StudentDetailComponent) },
  { path: 'add-student', loadComponent: () => import('./components/add-student/add-student.component').then(m => m.AddStudentComponent) },
  { path: 'edit-student/:id', loadComponent: () => import('./components/update-student/update-student.component').then(m => m.UpdateStudentComponent) },
  { path: 'reactive-form', loadComponent: () => import('./components/reactive-form/reactive-form.component').then(m => m.ReactiveFormComponent) },
  { path: 'about', loadComponent: () => import('./components/about/about.component').then(m => m.AboutComponent) },
  { path: '**', loadComponent: () => import('./components/not-found/not-found.component').then(m => m.NotFoundComponent) },
];
