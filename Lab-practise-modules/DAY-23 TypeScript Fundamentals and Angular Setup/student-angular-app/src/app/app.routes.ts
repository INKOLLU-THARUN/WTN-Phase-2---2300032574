import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { Student } from './pages/student/student';

export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home', component: Home, title: 'Home | Student Management' },
  { path: 'student', component: Student, title: 'Student Profile' },
  { path: '**', redirectTo: 'home' },
];
