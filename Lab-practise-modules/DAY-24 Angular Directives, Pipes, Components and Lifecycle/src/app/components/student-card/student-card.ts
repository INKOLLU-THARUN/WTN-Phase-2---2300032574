import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Student } from '../../models/student';

@Component({
  selector: 'app-student-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './student-card.html',
  styleUrl: './student-card.css',
})
export class StudentCardComponent {
  @Input({ required: true }) student!: Student;
  @Output() selected = new EventEmitter<Student>();

  selectStudent(): void {
    this.selected.emit(this.student);
  }

  statusClass(status: Student['status']): Record<string, boolean> {
    return {
      'status-active': status === 'Active',
      'status-inactive': status === 'Inactive',
      'status-graduated': status === 'Graduated',
    };
  }
}
