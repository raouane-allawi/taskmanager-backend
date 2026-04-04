package com.taskmanager.backend.service;

import com.taskmanager.backend.dto.request.TaskRequest;
import com.taskmanager.backend.dto.response.TaskResponse;
import com.taskmanager.backend.entity.Task;
import com.taskmanager.backend.entity.User;
import com.taskmanager.backend.enums.TaskStatus;
import com.taskmanager.backend.repository.ProjectRepository;
import com.taskmanager.backend.repository.TaskRepository;
import com.taskmanager.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    public TaskResponse createTask(Long projectId, TaskRequest request) {
        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus())
                .priority(request.getPriority())
                .deadline(request.getDeadline())
                .project(projectRepository.findById(projectId)
                        .orElseThrow(() -> new RuntimeException("Project not found")))
                .build();

        if (request.getAssignedToId() != null) {
            User assignee = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            task.setAssignedTo(assignee);
            notificationService.notify(assignee,
                    "You have been assigned to task: " + task.getTitle());
        }

        return toResponse(taskRepository.save(task));
    }

    public List<TaskResponse> getTasksByProject(Long projectId) {
        return taskRepository.findByProjectId(projectId)
                .stream().map(this::toResponse).toList();
    }

    public List<TaskResponse> getMyTasks() {
        User currentUser = userService.getCurrentUser();
        return taskRepository.findByAssignedTo(currentUser)
                .stream().map(this::toResponse).toList();
    }

    public TaskResponse getTaskById(Long id) {
        return toResponse(findById(id));
    }

    public TaskResponse updateTask(Long id, TaskRequest request) {
        Task task = findById(id);
        User currentUser = userService.getCurrentUser();

        boolean isAssignee = task.getAssignedTo() != null &&
                task.getAssignedTo().getId().equals(currentUser.getId());
        boolean isProjectOwner = task.getProject().getOwner().getId().equals(currentUser.getId());

        if (!isAssignee && !isProjectOwner) {
            throw new RuntimeException("Not authorized to modify this task");
        }

        TaskStatus oldStatus = task.getStatus();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setDeadline(request.getDeadline());

        if (request.getStatus() != null && !request.getStatus().equals(oldStatus)) {
            task.setStatus(request.getStatus());
            if (task.getAssignedTo() != null) {
                notificationService.notify(task.getAssignedTo(),
                        "Task '" + task.getTitle() + "' status changed to: "
                                + request.getStatus());
            }
        }

        if (isProjectOwner && request.getAssignedToId() != null) {
            User assignee = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            task.setAssignedTo(assignee);
            notificationService.notify(assignee,
                    "You have been assigned to task: " + task.getTitle());
        }

        return toResponse(taskRepository.save(task));
    }

    public TaskResponse updateStatus(Long id, TaskStatus status) {
        Task task = findById(id);
        User currentUser = userService.getCurrentUser();

        boolean isAssignee = task.getAssignedTo() != null &&
                task.getAssignedTo().getId().equals(currentUser.getId());
        boolean isProjectOwner = task.getProject().getOwner().getId().equals(currentUser.getId());

        if (!isAssignee && !isProjectOwner) {
            throw new RuntimeException("Not authorized to change this task status");
        }

        task.setStatus(status);

        if (task.getAssignedTo() != null &&
                !task.getAssignedTo().getId().equals(currentUser.getId())) {
            notificationService.notify(task.getAssignedTo(),
                    "Task '" + task.getTitle() + "' status changed to: " + status);
        }

        return toResponse(taskRepository.save(task));
    }

    public void deleteTask(Long id) {
        Task task = findById(id);
        User currentUser = userService.getCurrentUser();

        boolean isProjectOwner = task.getProject().getOwner().getId().equals(currentUser.getId());

        if (!isProjectOwner) {
            throw new RuntimeException("Only the project owner can delete tasks");
        }

        taskRepository.deleteById(id);
    }

    private Task findById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
    }

    public TaskResponse toResponse(Task task) {
        User currentUser = userService.getCurrentUser();

        boolean isAssignee = task.getAssignedTo() != null &&
                task.getAssignedTo().getId().equals(currentUser.getId());
        boolean isProjectOwner = task.getProject().getOwner() != null &&
                task.getProject().getOwner().getId().equals(currentUser.getId());

        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .deadline(task.getDeadline())
                .assignedTo(task.getAssignedTo() != null
                        ? userService.toResponse(task.getAssignedTo()) : null)
                .projectId(task.getProject().getId())
                .projectName(task.getProject().getName())
                .canModify(isAssignee || isProjectOwner)
                .canDelete(isProjectOwner)
                .build();
    }
}