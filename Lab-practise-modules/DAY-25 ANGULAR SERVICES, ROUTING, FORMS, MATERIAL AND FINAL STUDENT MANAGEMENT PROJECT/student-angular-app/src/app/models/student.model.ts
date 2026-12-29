export interface Student {
  studentId?: number;
  studentName: string;
  email: string;
  phone: string;
  department: string;
  course: string;
  year: number;
  admissionDate?: string;
  status: 'Active' | 'Inactive';
}

