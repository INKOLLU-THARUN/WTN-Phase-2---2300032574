package com.example.marks;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MarksRepository extends JpaRepository<Marks,Long> {
 Page<Marks> findByStudentId(Long studentId,Pageable pageable);
 Page<Marks> findByCourseId(Long courseId,Pageable pageable);
 List<Marks> findByStudentId(Long studentId);
 List<Marks> findByStudentIdAndSemester(Long studentId,int semester);
}
