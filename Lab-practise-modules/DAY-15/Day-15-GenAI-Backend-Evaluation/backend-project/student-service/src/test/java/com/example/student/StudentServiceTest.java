package com.example.student;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentRepository repository;
    @InjectMocks StudentService service;

    @Test void createValidStudent() {
        Student student = new Student("Asha", "asha@example.com", "CSE");
        when(repository.existsByEmail("asha@example.com")).thenReturn(false);
        when(repository.save(student)).thenReturn(student);
        assertEquals(student, service.create(student));
        verify(repository).save(student);
    }

    @Test void rejectDuplicateEmail() {
        Student student = new Student("Asha", "asha@example.com", "CSE");
        when(repository.existsByEmail("asha@example.com")).thenReturn(true);
        assertThrows(DataIntegrityViolationException.class, () -> service.create(student));
        verify(repository, never()).save(any());
    }

    @Test void getExistingStudent() {
        Student student = new Student("Ravi", "ravi@example.com", "ECE");
        student.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(student));
        assertEquals(student, service.getById(1L));
    }

    @Test void getMissingStudent() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(StudentNotFoundException.class, () -> service.getById(99L));
    }

    @Test void rejectInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> service.getById(0L));
    }

    @Test void getAllStudents() {
        when(repository.findAll()).thenReturn(List.of(new Student("A", "a@example.com", "CSE")));
        assertEquals(1, service.getAll().size());
    }

    @Test void updateStudent() {
        Student existing = new Student("Old", "old@example.com", "CSE");
        existing.setId(1L);
        Student changes = new Student("New", "new@example.com", "ECE");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        Student updated = service.update(1L, changes);
        assertEquals("New", updated.getName());
        assertEquals("new@example.com", updated.getEmail());
    }

    @Test void deleteExistingStudent() {
        when(repository.existsById(1L)).thenReturn(true);
        service.delete(1L);
        verify(repository).deleteById(1L);
    }

    @Test void deleteMissingStudent() {
        when(repository.existsById(99L)).thenReturn(false);
        assertThrows(StudentNotFoundException.class, () -> service.delete(99L));
        verify(repository, never()).deleteById(any());
    }
}
