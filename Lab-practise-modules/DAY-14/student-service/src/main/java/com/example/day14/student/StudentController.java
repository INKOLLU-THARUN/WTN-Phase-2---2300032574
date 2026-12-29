package com.example.day14.student;
import java.util.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/students")
public class StudentController {
  private final Map<Long,Map<String,Object>> students=new LinkedHashMap<>();
  public StudentController(){students.put(1L,new LinkedHashMap<>(Map.of("id",1,"name","Riya","grade","A")));students.put(2L,new LinkedHashMap<>(Map.of("id",2,"name","Aman","grade","B"))); }
  @GetMapping public Collection<Map<String,Object>> all(){return students.values();}
  @GetMapping("/{id}") public Map<String,Object> get(@PathVariable Long id){if(!students.containsKey(id))throw new NoSuchElementException("Student not found");return students.get(id);}
  @PostMapping public Map<String,Object> create(@RequestBody Map<String,Object> body){long id=students.size()+1L;body.put("id",id);students.put(id,body);return body;}
}
