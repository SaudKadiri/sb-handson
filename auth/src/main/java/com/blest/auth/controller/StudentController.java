package com.blest.auth.controller;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;


@RestController
@RequestMapping("/students")
public class StudentController {
    @GetMapping("/")
    public List<String> getStudents() {
        return List.of("Saud", "Harry", "Daniel", "Smith");
    }
    
}
