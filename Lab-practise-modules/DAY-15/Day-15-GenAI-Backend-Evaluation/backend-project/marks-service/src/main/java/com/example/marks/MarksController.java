package com.example.marks;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/marks")
public class MarksController {
 private final MarksService service; public MarksController(MarksService service){this.service=service;}
 @PostMapping public ResponseEntity<Marks> create(@Valid @RequestBody Marks m){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(m));}
 @GetMapping public Page<Marks> all(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){return service.all(PageRequest.of(page,size));}
 @GetMapping("/{id}") public Marks get(@PathVariable Long id){return service.get(id);}
 @PutMapping("/{id}") public Marks update(@PathVariable Long id,@Valid @RequestBody Marks m){return service.update(id,m);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.delete(id);}
 @GetMapping("/student/{studentId}") public Page<Marks> byStudent(@PathVariable Long studentId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){return service.byStudent(studentId,PageRequest.of(page,size));}
 @GetMapping("/course/{courseId}") public Page<Marks> byCourse(@PathVariable Long courseId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){return service.byCourse(courseId,PageRequest.of(page,size));}
 @GetMapping("/student/{studentId}/result") public ResultSummary result(@PathVariable Long studentId){return service.result(studentId);}
 @GetMapping("/student/{studentId}/semester/{semester}") public ResultSummary semester(@PathVariable Long studentId,@PathVariable int semester){return service.semesterResult(studentId,semester);}
}
