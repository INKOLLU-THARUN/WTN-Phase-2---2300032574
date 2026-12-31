package com.example.studentmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.exception.DuplicateStudentException;
import com.example.studentmanagement.exception.StudentNotFoundException;
import com.example.studentmanagement.repository.StudentRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student sampleStudent;

    @BeforeEach
    void setUp() {
        sampleStudent = new Student(1L, "Aarav Sharma", "Computer Science", "aarav@example.com", 88.5);
    }

    @Test
    void getAllStudents_shouldReturnListOfStudents() {
        Student second = new Student(2L, "Diya Nair", "Electronics", "diya@example.com", 92.0);
        when(studentRepository.findAll()).thenReturn(List.of(sampleStudent, second));

        List<Student> result = studentService.getAllStudents();

        assertEquals(2, result.size());
        assertEquals("Aarav Sharma", result.get(0).getStudentName());
        verify(studentRepository, times(1)).findAll();
    }

    @Test
    void getStudentById_shouldReturnStudentWhenFound() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));

        Student result = studentService.getStudentById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("aarav@example.com", result.getEmail());
        verify(studentRepository, times(1)).findById(1L);
    }

    @Test
    void getStudentById_shouldThrowExceptionWhenNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> studentService.getStudentById(99L));
        verify(studentRepository, times(1)).findById(99L);
    }

    @Test
    void createStudent_shouldSaveAndReturnStudent() {
        Student newStudent = new Student(null, "Rohan Verma", "IT", "rohan@example.com", 81.0);
        Student savedStudent = new Student(3L, "Rohan Verma", "IT", "rohan@example.com", 81.0);

        when(studentRepository.existsByEmailIgnoreCase("rohan@example.com")).thenReturn(false);
        when(studentRepository.save(newStudent)).thenReturn(savedStudent);

        Student result = studentService.createStudent(newStudent);

        assertNotNull(result.getId());
        assertEquals(3L, result.getId());
        assertEquals("Rohan Verma", result.getStudentName());
        verify(studentRepository, times(1)).existsByEmailIgnoreCase("rohan@example.com");
        verify(studentRepository, times(1)).save(newStudent);
    }

    @Test
    void createStudent_shouldThrowExceptionWhenEmailExists() {
        Student duplicate = new Student(null, "Duplicate", "CS", "aarav@example.com", 75.0);
        when(studentRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(true);

        assertThrows(DuplicateStudentException.class, () -> studentService.createStudent(duplicate));
        verify(studentRepository, times(1)).existsByEmailIgnoreCase("aarav@example.com");
        verify(studentRepository, never()).save(any());
    }

    @Test
    void updateStudent_shouldUpdateExistingStudent() {
        Student updatedPayload = new Student(null, "Aarav Updated", "AI", "aarav@example.com", 95.0);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.save(sampleStudent)).thenReturn(sampleStudent);

        Student result = studentService.updateStudent(1L, updatedPayload);

        assertEquals("Aarav Updated", result.getStudentName());
        assertEquals("AI", result.getDepartment());
        assertEquals(95.0, result.getMarks());
        verify(studentRepository, times(1)).findById(1L);
        verify(studentRepository, times(1)).save(sampleStudent);
    }

    @Test
    void updateStudent_shouldThrowExceptionWhenEmailBelongsToAnotherStudent() {
        Student other = new Student(2L, "Diya Nair", "ECE", "diya@example.com", 92.0);
        Student updatedPayload = new Student(null, "Aarav Updated", "AI", "DIYA@example.com", 95.0);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.existsByEmailIgnoreCase("DIYA@example.com")).thenReturn(true);

        assertThrows(DuplicateStudentException.class,
                () -> studentService.updateStudent(1L, updatedPayload));
        verify(studentRepository, never()).save(any());
    }

    @Test
    void updateStudent_shouldThrowExceptionWhenStudentIsMissing() {
        Student updatedPayload = new Student(null, "Aarav Updated", "AI", "aarav@example.com", 95.0);
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class,
                () -> studentService.updateStudent(99L, updatedPayload));
        verify(studentRepository, never()).save(any());
    }

    @Test
    void deleteStudent_shouldDeleteExistingStudent() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));

        studentService.deleteStudent(1L);

        verify(studentRepository, times(1)).findById(1L);
        verify(studentRepository, times(1)).delete(sampleStudent);
    }

    @Test
    void deleteStudent_shouldThrowExceptionWhenStudentIsMissing() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent(99L));
        verify(studentRepository, never()).delete(any());
    }
}
