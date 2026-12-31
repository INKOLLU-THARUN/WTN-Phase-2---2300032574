package com.example.marksservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.marksservice.entity.Marks;
import com.example.marksservice.exception.InvalidMarksException;
import com.example.marksservice.exception.MarksNotFoundException;
import com.example.marksservice.repository.MarksRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MarksServiceTest {
    @Mock private MarksRepository marksRepository;
    @InjectMocks private MarksService marksService;

    @Test
    void createAndFilterMarks() {
        Marks marks = new Marks(null, 1L, 1L, "Java Programming", 85, 100);
        when(marksRepository.save(marks)).thenReturn(new Marks(1L, 1L, 1L, "Java Programming", 85, 100));
        assertEquals(1L, marksService.createMarks(marks).getId());

        when(marksRepository.findByStudentId(1L)).thenReturn(List.of(marks));
        assertEquals(1, marksService.getMarksByStudentId(1L).size());
        verify(marksRepository).findByStudentId(1L);
    }

    @Test
    void rejectMarksAboveMaximum() {
        Marks marks = new Marks(null, 1L, 1L, "Java", 101, 100);
        assertThrows(InvalidMarksException.class, () -> marksService.createMarks(marks));
    }

    @Test
    void missingRecordThrowsNotFound() {
        when(marksRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(MarksNotFoundException.class, () -> marksService.getMarksById(99L));
    }
}
