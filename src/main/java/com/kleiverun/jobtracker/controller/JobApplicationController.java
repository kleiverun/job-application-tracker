/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kleiverun.jobtracker.controller;

import com.kleiverun.jobtracker.model.JobApplication;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.kleiverun.jobtracker.service.JobApplicationService;

/**
 *
 * @author kleiv
 */
@RestController
@RequestMapping("/api/applications")
public class JobApplicationController {
    
    private final JobApplicationService service;
    
    public JobApplicationController(JobApplicationService service){
        this.service = service; 
    }
    
    // GET /api/applications  -> list all
    @GetMapping
    public List<JobApplication> getAll() {
        return service.findAll();
    }

    // GET /api/applications/{id}  -> get one, or 404 if not found
    @GetMapping("/{id}")
    public ResponseEntity<JobApplication> getById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/applications  -> create new
    @PostMapping
    public ResponseEntity<JobApplication> create(@RequestBody JobApplication application) {
        JobApplication saved = service.save(application);
        return ResponseEntity.status(201).body(saved);
    }

    // PUT /api/applications/{id}  -> update, or 404 if not found
    @PutMapping("/{id}")
    public ResponseEntity<JobApplication> update(@PathVariable Long id, @RequestBody JobApplication application) {
        JobApplication updated = service.update(id, application);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    // DELETE /api/applications/{id}  -> delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
