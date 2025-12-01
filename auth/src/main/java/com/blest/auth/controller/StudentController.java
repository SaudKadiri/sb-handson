package com.blest.auth.controller;

import org.springframework.web.bind.annotation.RestController;

import com.blest.auth.dto.UserResponse;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequestMapping("/students")
public class StudentController {
     private final Set<String> students = new HashSet<>(
        List.of("Saud", "Harry", "Daniel", "Smith")
    );

    @GetMapping("/")
    public Set<String> getStudents() {
        return students;
    }

    @PostMapping("/add/{newStudent}")
    public ResponseEntity<UserResponse> postMethodName(@PathVariable String newStudent) {
        if (students.add(newStudent)) {
            return ResponseEntity.ok(new UserResponse("Successfully Added `" + newStudent + "`"));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new UserResponse(String.format("Failed to add `%s`, as user with same name exists already.", newStudent)));
    }    
}
