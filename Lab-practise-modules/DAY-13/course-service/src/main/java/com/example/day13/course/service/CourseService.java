package com.example.day13.course.service;

import com.example.day13.course.dto.CourseRequest;
import com.example.day13.course.dto.CourseResponse;
import com.example.day13.course.entity.Course;
import com.example.day13.course.exception.ApiException;
import com.example.day13.course.repository.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository repository;

    public CourseService(CourseRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CourseResponse create(CourseRequest request) {
        Course course = new Course();
        apply(course, request);
        return toResponse(repository.save(course));
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse findById(Long id) {
        return toResponse(getRequired(id));
    }

    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = getRequired(id);
        apply(course, request);
        return toResponse(repository.save(course));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        repository.deleteById(id);
    }

    private Course getRequired(Long id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    private ApiException notFound(Long id) {
        return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Course " + id + " was not found.");
    }

    private void apply(Course course, CourseRequest request) {
        course.setCourseName(request.courseName().trim());
        course.setDescription(request.description().trim());
        course.setDuration(request.duration());
        course.setInstructor(request.instructor().trim());
        course.setCategory(request.category().trim());
        course.setDifficultyLevel(request.difficultyLevel());
    }

    private CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getCourseName(),
                course.getDescription(),
                course.getDuration(),
                course.getInstructor(),
                course.getCategory(),
                course.getDifficultyLevel());
    }
}
