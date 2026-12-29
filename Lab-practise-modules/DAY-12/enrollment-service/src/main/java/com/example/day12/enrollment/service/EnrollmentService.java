package com.example.day12.enrollment.service;
import com.example.day12.enrollment.dto.*;
import com.example.day12.enrollment.entity.Enrollment;
import com.example.day12.enrollment.event.*;
import com.example.day12.enrollment.exception.*;
import com.example.day12.enrollment.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;
import java.time.Instant;
import java.util.*;
@Service
public class EnrollmentService {
    private final EnrollmentRepository repository;
    private final RestTemplate restTemplate;
    private final EnrollmentEventProducer producer;
    public EnrollmentService(EnrollmentRepository repository,RestTemplate restTemplate,EnrollmentEventProducer producer){this.repository=repository;this.restTemplate=restTemplate;this.producer=producer;}
    public EnrollmentResponse create(EnrollmentRequest request){
        if(request.studentId()==null||request.courseId()==null)throw new EnrollmentValidationException("Student ID and course ID are required");
        Map<String,Object> student=validate("STUDENT-SERVICE","http://STUDENT-SERVICE/students/"+request.studentId(),"Student");
        Map<String,Object> course=validate("COURSE-SERVICE","http://COURSE-SERVICE/courses/"+request.courseId(),"Course");
        Instant now=Instant.now();
        Enrollment enrollment=repository.save(new Enrollment(request.studentId(),request.courseId(),now,"CREATED"));
        String studentName=Objects.toString(student.get("name"),null);
        String courseName=Objects.toString(course.get("courseName"),null);
        EnrollmentCreatedEvent event=new EnrollmentCreatedEvent(UUID.randomUUID(),enrollment.getId(),enrollment.getStudentId(),studentName,enrollment.getCourseId(),courseName,enrollment.getEnrollmentDate(),Instant.now());
        producer.publish(event);
        return toResponse(enrollment);
    }
    private Map<String,Object> validate(String service,String url,String label){
        try {
            Map<String,Object> result=restTemplate.getForObject(url,Map.class);
            if(result==null) throw new ResourceNotFoundException(label+" not found");
            return result;
        }
        catch(HttpClientErrorException.NotFound ex){throw new ResourceNotFoundException(label+" not found");}
        catch(RestClientException ex){throw new EnrollmentValidationException(label+" could not be reached via Eureka service "+service);}
    }
    public List<EnrollmentResponse> findAll(){return repository.findAll().stream().map(this::toResponse).toList();}
    public EnrollmentResponse findById(Long id){return toResponse(repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Enrollment not found: "+id)));}
    public void delete(Long id){if(!repository.existsById(id))throw new ResourceNotFoundException("Enrollment not found: "+id);repository.deleteById(id);}
    private EnrollmentResponse toResponse(Enrollment e){return new EnrollmentResponse(e.getId(),e.getStudentId(),e.getCourseId(),e.getEnrollmentDate(),e.getStatus());}
}
