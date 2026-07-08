/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kleiverun.jobtracker.service;

import com.kleiverun.jobtracker.model.JobApplication;
import java.util.List;
import java.util.Optional;
import com.kleiverun.jobtracker.repository.JobApplicationRepository;
import org.springframework.stereotype.Service;

/**
 *
 * @author kleiv
 */
@Service
public class JobApplicationService {
    private final JobApplicationRepository repository;
    
    public JobApplicationService(JobApplicationRepository repository){
        this.repository = repository;
    }
    public List<JobApplication> findAll(){
        return repository.findAll();
    }
    public Optional<JobApplication> findById(Long id){
        return  repository.findById(id);
    }
    public JobApplication save(JobApplication application){
        return repository.save(application);
    }
    public JobApplication update(Long id, JobApplication updatedData){
        return repository.findById(id)
                .map(existing -> {
                    existing.setCompany(updatedData.getCompany());
                    existing.setPosition(updatedData.getPosition());
                    existing.setStatus(updatedData.getStatus());
                    existing.setAppliedDate(updatedData.getAppliedDate());
                    existing.setNotes(updatedData.getNotes());
                return repository.save(existing);
                })
                .orElse(null);
    }
    public void deleteById(Long id){
         repository.deleteById(id);
    }
}
