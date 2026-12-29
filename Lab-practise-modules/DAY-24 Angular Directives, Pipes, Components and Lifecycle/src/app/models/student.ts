export type StudentStatus = 'Active' | 'Inactive' | 'Graduated';

export interface Student {
  id: number;
  name: string;
  email: string;
  department: string;
  course: string;
  admissionDate: Date;
  fee: number;
  marks: number;
  status: StudentStatus;
}
