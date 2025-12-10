package com.construction.service;

import com.construction.dto.ProjectRequest;
import com.construction.entity.Project;
import com.construction.mapper.ProjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectMapper projectMapper;
    private final UserService userService;

    public List<Project> getAllProjects() {
        return projectMapper.findAll();
    }

    public Project getProjectById(Long id) {
        return projectMapper.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found with id: " + id));
    }

    public List<Project> getProjectsByStatus(String status) {
        return projectMapper.findByStatus(status);
    }

    @Transactional
    public Project createProject(ProjectRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Long userId = userService.getUserByUsername(username).getId();

        Project project = Project.builder()
                .projectName(request.getProjectName())
                .client(request.getClient())
                .location(request.getLocation())
                .contractAmount(request.getContractAmount())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .description(request.getDescription())
                .notes(request.getNotes())
                .status(Project.ProjectStatus.valueOf(request.getStatus()))
                .createdBy(userId)
                .build();

        projectMapper.insert(project);
        return project;
    }

    @Transactional
    public Project updateProject(Long id, ProjectRequest request) {
        Project existingProject = getProjectById(id);

        existingProject.setProjectName(request.getProjectName());
        existingProject.setClient(request.getClient());
        existingProject.setLocation(request.getLocation());
        existingProject.setContractAmount(request.getContractAmount());
        existingProject.setStartDate(request.getStartDate());
        existingProject.setEndDate(request.getEndDate());
        existingProject.setDescription(request.getDescription());
        existingProject.setNotes(request.getNotes());
        existingProject.setStatus(Project.ProjectStatus.valueOf(request.getStatus()));

        projectMapper.update(existingProject);
        return existingProject;
    }

    @Transactional
    public void deleteProject(Long id) {
        getProjectById(id);
        projectMapper.delete(id);
    }
}
