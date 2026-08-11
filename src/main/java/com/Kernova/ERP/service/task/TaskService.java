package com.Kernova.ERP.service.task;

import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.Project;
import com.Kernova.ERP.domain.model.Task;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.domain.repository.ProjectRepository;
import com.Kernova.ERP.domain.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final EmployeeRepository employeeRepository;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            EmployeeRepository employeeRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.employeeRepository = employeeRepository;
    }

    public Task createTask(Long projectId, Long employeeId, String title, String description,
                           String priority, String status, LocalDate deadline) {
        validateTitle(title);
        validatePriority(priority);
        validateStatus(status);

        Project project = null;
        if (projectId != null) {
            project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new IllegalArgumentException("Project not found with ID: " + projectId));
        }

        Employee employee = null;
        if (employeeId != null) {
            employee = employeeRepository.findById(employeeId)
                    .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employeeId));
        }

        Task task = new Task();
        task.setProject(project);
        task.setEmployee(employee);
        task.setTitle(title.trim());
        task.setDescription(description);
        task.setPriority(priority);
        task.setStatus(status);
        task.setDeadline(deadline);

        return taskRepository.save(task);
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task getTaskById(Long id) {
        if (id == null) throw new IllegalArgumentException("Task ID cannot be null");
        return taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with ID: " + id));
    }

    public List<Task> getTasksByProject(Long projectId) {
        if (projectId == null) throw new IllegalArgumentException("Project ID cannot be null");
        return taskRepository.findByProjectId(projectId);
    }

    public List<Task> getTasksByEmployee(Long employeeId) {
        if (employeeId == null) throw new IllegalArgumentException("Employee ID cannot be null");
        return taskRepository.findByEmployeeId(employeeId);
    }

    public List<Task> getTasksByStatus(String status) {
        if (status == null || status.trim().isEmpty()) throw new IllegalArgumentException("Status cannot be blank");
        return taskRepository.findByStatus(status.trim());
    }

    public Task updateTask(Long id, Long projectId, Long employeeId, String title, String description,
                           String priority, String status, LocalDate deadline) {
        validateTitle(title);
        validatePriority(priority);
        validateStatus(status);

        Task existing = getTaskById(id);

        Project project = null;
        if (projectId != null) {
            project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new IllegalArgumentException("Project not found with ID: " + projectId));
        }

        Employee employee = null;
        if (employeeId != null) {
            employee = employeeRepository.findById(employeeId)
                    .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employeeId));
        }

        existing.setProject(project);
        existing.setEmployee(employee);
        existing.setTitle(title.trim());
        existing.setDescription(description);
        existing.setPriority(priority);
        existing.setStatus(status);
        existing.setDeadline(deadline);

        return taskRepository.save(existing);
    }

    public void deleteTask(Long id) {
        getTaskById(id);
        taskRepository.deleteById(id);
    }

    private void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be null or blank");
        }
        if (title.length() > 150) {
            throw new IllegalArgumentException("Task title must not exceed 150 characters");
        }
    }

    private void validatePriority(String priority) {
        if (priority != null && priority.length() > 20) {
            throw new IllegalArgumentException("Priority must not exceed 20 characters");
        }
    }

    private void validateStatus(String status) {
        if (status != null && status.length() > 30) {
            throw new IllegalArgumentException("Status must not exceed 30 characters");
        }
    }
}
