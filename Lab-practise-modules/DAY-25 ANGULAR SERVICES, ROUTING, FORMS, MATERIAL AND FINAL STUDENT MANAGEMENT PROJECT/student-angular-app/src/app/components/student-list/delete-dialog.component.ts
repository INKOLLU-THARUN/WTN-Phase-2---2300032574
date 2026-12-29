import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Student } from '../../models/student.model';

@Component({
  standalone: true,
  imports: [MatDialogModule, MatButtonModule, MatIconModule],
  template: `
    <h2 mat-dialog-title>Delete student?</h2>
    <mat-dialog-content>
      <p>Are you sure you want to delete <strong>{{ data.studentName }}</strong>?</p>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cancel</button>
      <button mat-raised-button color="warn" [mat-dialog-close]="true"><mat-icon>delete</mat-icon> Delete</button>
    </mat-dialog-actions>
  `,
})
export class DeleteDialogComponent {
  constructor(
    @Inject(MAT_DIALOG_DATA) public readonly data: Student,
    public readonly dialogRef: MatDialogRef<DeleteDialogComponent>,
  ) {}
}
