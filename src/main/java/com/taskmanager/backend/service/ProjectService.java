package com.taskmanager.backend.service;

import com.taskmanager.backend.dto.request.ProjectRequest;
import com.taskmanager.backend.dto.response.ProjectResponse;
import com.taskmanager.backend.entity.Project;
import com.taskmanager.backend.entity.User;
import com.taskmanager.backend.repository.ProjectRepository;
import com.taskmanager.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public ProjectResponse createProject(ProjectRequest request) {
        User currentUser = userService.getCurrentUser();
        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .owner(currentUser)
                .build();
        project.getMembers().add(currentUser);
        return toResponse(projectRepository.save(project));
    }

    public List<ProjectResponse> getMyProjects() {
        User currentUser = userService.getCurrentUser();
        return projectRepository.findByMembersContaining(currentUser)
                .stream().map(this::toResponse).toList();
    }

    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    public ProjectResponse getProjectById(Long id) {
        return toResponse(findById(id));
    }

    public ProjectResponse updateProject(Long id, ProjectRequest request) {
        Project project = findById(id);
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        return toResponse(projectRepository.save(project));
    }

    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }

    public ProjectResponse addMember(Long projectId, Long userId) {
        Project project = findById(projectId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!project.getMembers().contains(user)) {
            project.getMembers().add(user);
        }
        return toResponse(projectRepository.save(project));
    }

    public ProjectResponse removeMember(Long projectId, Long userId) {
        Project project = findById(projectId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        project.getMembers().remove(user);
        return toResponse(projectRepository.save(project));
    }

    private Project findById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
    }

    public ProjectResponse toResponse(Project project) {
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .createdAt(project.getCreatedAt())
                .owner(userService.toResponse(project.getOwner()))
                .members(project.getMembers().stream()
                        .map(userService::toResponse).toList())
                .taskCount(project.getTasks().size())
                .build();
    }
}