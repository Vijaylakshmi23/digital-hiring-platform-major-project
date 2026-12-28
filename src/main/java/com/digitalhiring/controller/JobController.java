package com.digitalhiring.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.digitalhiring.entity.Job;
import com.digitalhiring.entity.JobStatus;
import com.digitalhiring.service.JobService;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    public static class JobStatusRequest {
        private JobStatus status;

        public JobStatus getStatus() {
            return status;
        }

        public void setStatus(JobStatus status) {
            this.status = status;
        }
    }

    @PostMapping
    public ResponseEntity<Job> createJob(
            @Valid @RequestBody Job job,
            Authentication authentication) {

        Job createdJob = jobService.createJob(
                authentication.getName(), job);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdJob);
    }

    @GetMapping
    public ResponseEntity<List<Job>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/my")
    public ResponseEntity<List<Job>> getMyJobs(
            Authentication authentication) {

        return ResponseEntity.ok(
                jobService.getJobsByEmployer(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Job> getJobById(
            @PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Job> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody Job changes,
            Authentication authentication) {
        return ResponseEntity.ok(
                jobService.updateJob(authentication.getName(), id, changes));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Job> updateJobStatus(
            @PathVariable Long id,
            @RequestBody JobStatusRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(
                jobService.updateJobStatus(
                        authentication.getName(), id, request.getStatus()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJob(
            @PathVariable Long id,
            Authentication authentication) {
        jobService.deleteJob(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search/location")
    public ResponseEntity<List<Job>> searchByLocation(
            @RequestParam String location) {
        return ResponseEntity.ok(
                jobService.searchJobsByLocation(location));
    }

    @GetMapping("/search/skill")
    public ResponseEntity<List<Job>> searchBySkill(
            @RequestParam String skill) {
        return ResponseEntity.ok(
                jobService.searchJobsBySkill(skill));
    }
}
