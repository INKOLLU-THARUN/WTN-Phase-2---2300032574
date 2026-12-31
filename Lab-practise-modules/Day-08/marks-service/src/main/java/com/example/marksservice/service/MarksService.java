package com.example.marksservice.service;

import com.example.marksservice.entity.Marks;
import com.example.marksservice.exception.InvalidMarksException;
import com.example.marksservice.exception.MarksNotFoundException;
import com.example.marksservice.repository.MarksRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MarksService {
    private final MarksRepository marksRepository;

    public MarksService(MarksRepository marksRepository) {
        this.marksRepository = marksRepository;
    }

    @Transactional(readOnly = true)
    public List<Marks> getAllMarks() { return marksRepository.findAll(); }

    @Transactional(readOnly = true)
    public Marks getMarksById(Long id) {
        return marksRepository.findById(id).orElseThrow(() -> new MarksNotFoundException(id));
    }

    public Marks createMarks(Marks marks) {
        validateMarks(marks);
        return marksRepository.save(marks);
    }

    public Marks updateMarks(Long id, Marks updated) {
        Marks existing = marksRepository.findById(id).orElseThrow(() -> new MarksNotFoundException(id));
        validateMarks(updated);
        existing.setStudentId(updated.getStudentId());
        existing.setCourseId(updated.getCourseId());
        existing.setSubject(updated.getSubject());
        existing.setMarksObtained(updated.getMarksObtained());
        existing.setMaximumMarks(updated.getMaximumMarks());
        return marksRepository.save(existing);
    }

    public void deleteMarks(Long id) {
        Marks existing = marksRepository.findById(id).orElseThrow(() -> new MarksNotFoundException(id));
        marksRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public List<Marks> getMarksByStudentId(Long studentId) {
        return marksRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<Marks> getMarksByCourseId(Long courseId) {
        return marksRepository.findByCourseId(courseId);
    }

    private void validateMarks(Marks marks) {
        if (marks.getMarksObtained() != null && marks.getMaximumMarks() != null
                && marks.getMarksObtained() > marks.getMaximumMarks()) {
            throw new InvalidMarksException("Marks obtained cannot exceed maximum marks");
        }
    }
}
