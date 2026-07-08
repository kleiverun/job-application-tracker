package com.kleiverun.jobtracker.repository;

import java.util.List;
import java.util.Optional;
import com.kleiverun.jobtracker.model.JobApplication;
import com.kleiverun.jobtracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByUser(User user);

    Optional<JobApplication> findByIdAndUser(Long id, User user);
}