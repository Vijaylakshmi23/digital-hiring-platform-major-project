package com.digitalhiring.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.digitalhiring.entity.Employer;
import com.digitalhiring.entity.Job;
import com.digitalhiring.entity.JobStatus;
import com.digitalhiring.entity.User;
import com.digitalhiring.repository.BookingRepository;
import com.digitalhiring.repository.EmployerRepository;
import com.digitalhiring.repository.JobApplicationRepository;
import com.digitalhiring.repository.JobRepository;
import com.digitalhiring.repository.UserRepository;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final EmployerRepository employerRepository;
    private final UserRepository userRepository;
    private final JobApplicationRepository applicationRepository;
    private final BookingRepository bookingRepository;

    public JobService(
            JobRepository jobRepository,
            EmployerRepository employerRepository,
            UserRepository userRepository,
            JobApplicationRepository applicationRepository,
            BookingRepository bookingRepository) {
        this.jobRepository = jobRepository;
        this.employerRepository = employerRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public Job createJob(String email, Job job) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found: " + email));

        Employer employer = employerRepository
                .findByUserId(user.getId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Create an employer profile first."));

        job.setId(null);
        job.setEmployer(employer);
        job.setStatus(JobStatus.OPEN);

        return jobRepository.save(job);
    }

    public List<Job> getAllJobs() {
        return jobRepository.findByStatus(JobStatus.OPEN);
    }

    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Job not found"));
    }

    public List<Job> searchJobsByLocation(String location) {
        return jobRepository
                .findByLocationContainingIgnoreCase(location);
    }

    public List<Job> searchJobsBySkill(String skill) {
        return jobRepository
                .findByRequiredSkillContainingIgnoreCase(skill);
    }

    public List<Job> getJobsByEmployer(String email) {
        return jobRepository.findByEmployer_User_Email(email);
    }

    @Transactional
    public Job updateJob(String email, Long jobId, Job changes) {
        Job job = getOwnedJob(email, jobId);

        if (job.getStatus() != JobStatus.OPEN) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only open jobs can be edited.");
        }

        if (bookingRepository.existsByJobId(jobId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This job has a booking and can no longer be edited.");
        }

        job.setTitle(changes.getTitle());
        job.setDescription(changes.getDescription());
        job.setRequiredSkill(changes.getRequiredSkill());
        job.setLocation(changes.getLocation());
        job.setJobType(changes.getJobType());
        job.setBudget(changes.getBudget());
        job.setStartDate(changes.getStartDate());
        job.setDurationDays(changes.getDurationDays());
        job.setNumberOfWorkers(changes.getNumberOfWorkers());

        return jobRepository.save(job);
    }

    @Transactional
    public Job updateJobStatus(String email, Long jobId, JobStatus newStatus) {
        Job job = getOwnedJob(email, jobId);

        if (newStatus != JobStatus.OPEN && newStatus != JobStatus.CLOSED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Job status must be OPEN or CLOSED.");
        }

        if (job.getStatus() == newStatus) {
            return job;
        }

        if (newStatus == JobStatus.CLOSED && job.getStatus() != JobStatus.OPEN) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only open jobs can be closed.");
        }

        if (newStatus == JobStatus.OPEN && job.getStatus() != JobStatus.CLOSED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only closed jobs can be reopened.");
        }

        if (newStatus == JobStatus.OPEN && bookingRepository.existsByJobId(jobId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A job with an existing booking cannot be reopened.");
        }

        job.setStatus(newStatus);
        return jobRepository.save(job);
    }

    @Transactional
    public void deleteJob(String email, Long jobId) {
        Job job = getOwnedJob(email, jobId);

        if (applicationRepository.existsByJobId(jobId)
                || bookingRepository.existsByJobId(jobId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This job has applications or bookings and cannot be deleted. Close it instead.");
        }

        jobRepository.delete(job);
    }

    private Job getOwnedJob(String email, Long jobId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED, "User not found."));

        Employer employer = employerRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN, "Employer profile not found."));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Job not found."));

        if (job.getEmployer() == null
                || !job.getEmployer().getId().equals(employer.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only manage your own job postings.");
        }

        return job;
    }
}
