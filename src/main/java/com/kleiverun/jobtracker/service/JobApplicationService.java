package com.kleiverun.jobtracker.service;

import java.util.List;
import java.util.Optional;
import com.kleiverun.jobtracker.model.JobApplication;
import com.kleiverun.jobtracker.model.User;
import com.kleiverun.jobtracker.repository.JobApplicationRepository;
import com.kleiverun.jobtracker.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class JobApplicationService {

    private final JobApplicationRepository repository;
    private final UserRepository userRepository;

    public JobApplicationService(JobApplicationRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public List<JobApplication> findAllForUser(String username) {
        User user = getUser(username);
        return repository.findByUser(user);
    }

    public Optional<JobApplication> findByIdForUser(Long id, String username) {
        User user = getUser(username);
        return repository.findByIdAndUser(id, user);
    }

    public JobApplication create(JobApplication application, String username) {
        User user = getUser(username);
        application.setUser(user);
        return repository.save(application);
    }

    public JobApplication update(Long id, JobApplication updatedData, String username) {
        User user = getUser(username);
        return repository.findByIdAndUser(id, user)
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

    public boolean deleteForUser(Long id, String username) {
        User user = getUser(username);
        return repository.findByIdAndUser(id, user)
                .map(existing -> {
                    repository.delete(existing);
                    return true;
                })
                .orElse(false);
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}