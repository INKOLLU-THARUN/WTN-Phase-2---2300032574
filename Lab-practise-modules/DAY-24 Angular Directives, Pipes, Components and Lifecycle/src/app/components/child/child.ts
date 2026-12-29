import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Student } from '../../models/student';

@Component({
  selector: 'app-child',
  standalone: true,
  templateUrl: './child.html',
  styleUrl: './child.css',
})
export class ChildComponent {
  @Input({ required: true }) student!: Student;
  @Output() studentSelected = new EventEmitter<Student>();

  select(): void {
    this.studentSelected.emit(this.student);
  }
}
