package com.example.marks;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class MarksService {
 private final MarksRepository repository; private final StudentClient studentClient; private final CourseClient courseClient;
 public MarksService(MarksRepository repository,StudentClient studentClient,CourseClient courseClient){this.repository=repository;this.studentClient=studentClient;this.courseClient=courseClient;}
 @Transactional public Marks create(Marks m){validateAndCalculate(m);validateReferences(m);return repository.save(m);}
 @Transactional(readOnly=true) public Marks get(Long id){return repository.findById(id).orElseThrow(()->new MarksNotFoundException(id));}
 @Transactional(readOnly=true) public Page<Marks> all(Pageable p){return repository.findAll(p);}
 @Transactional public Marks update(Long id,Marks m){Marks e=get(id);e.setStudentId(m.getStudentId());e.setCourseId(m.getCourseId());e.setSubjectName(m.getSubjectName());e.setInternalMarks(m.getInternalMarks());e.setExternalMarks(m.getExternalMarks());e.setMaximumMarks(m.getMaximumMarks());e.setSemester(m.getSemester());e.setAcademicYear(m.getAcademicYear());validateAndCalculate(e);validateReferences(e);return repository.save(e);}
 @Transactional public void delete(Long id){if(!repository.existsById(id))throw new MarksNotFoundException(id);repository.deleteById(id);}
 @Transactional(readOnly=true) public Page<Marks> byStudent(Long id,Pageable p){return repository.findByStudentId(id,p);}
 @Transactional(readOnly=true) public Page<Marks> byCourse(Long id,Pageable p){return repository.findByCourseId(id,p);}
 @Transactional(readOnly=true) public ResultSummary result(Long studentId){List<Marks> list=repository.findByStudentId(studentId);double avg=list.stream().mapToDouble(Marks::getPercentage).average().orElse(0);double total=list.stream().mapToDouble(Marks::getTotalMarks).sum();return new ResultSummary(studentId,list.size(),round(avg),round(total),gradeFor(avg),list);}
 @Transactional(readOnly=true) public ResultSummary semesterResult(Long studentId,int semester){List<Marks> list=repository.findByStudentIdAndSemester(studentId,semester);double avg=list.stream().mapToDouble(Marks::getPercentage).average().orElse(0);double total=list.stream().mapToDouble(Marks::getTotalMarks).sum();return new ResultSummary(studentId,list.size(),round(avg),round(total),gradeFor(avg),list);}
 private void validateReferences(Marks m){try{studentClient.getStudent(m.getStudentId());courseClient.getCourse(m.getCourseId());}catch(ServiceUnavailableException e){throw e;}}
 private void validateAndCalculate(Marks m){
  if(m.getInternalMarks()<0||m.getExternalMarks()<0)throw new IllegalArgumentException("Marks cannot be negative");
  if(m.getMaximumMarks()<=0)throw new IllegalArgumentException("Maximum marks must be positive");
  if(m.getInternalMarks()>m.getMaximumMarks()/2||m.getExternalMarks()>m.getMaximumMarks()/2)throw new IllegalArgumentException("Internal or external marks exceed the allowed maximum");
  double total=m.getInternalMarks()+m.getExternalMarks();double percentage=total/m.getMaximumMarks()*100;
  m.setTotalMarks(round(total));m.setPercentage(round(percentage));m.setGrade(gradeFor(percentage));
 }
 private String gradeFor(double p){if(p>=90)return "A+";if(p>=80)return "A";if(p>=70)return "B";if(p>=60)return "C";if(p>=50)return "D";return "F";}
 private double round(double v){return Math.round(v*100.0)/100.0;}
}
