package com.echomine.echomine.backend.controllers;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
public class HelloController {
    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<Resource> dashboard() {
        return ResponseEntity.ok(new ClassPathResource("static/index.html"));
    }

    @GetMapping("/api/health")
    public String hello(){
        return "Hello from Echomine!";

    }
}
