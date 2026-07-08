/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kleiverun.jobtracker.repository;

import com.kleiverun.jobtracker.model.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author kleiv
 */
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    
}
