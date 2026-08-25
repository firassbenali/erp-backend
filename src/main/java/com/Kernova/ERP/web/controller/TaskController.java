package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.Task;
import com.Kernova.ERP.service.task.TaskService;
import com.Kernova.ERP.web.dto.TaskDto;
import com.Kernova.ERP.web.dto.request.CreateTaskRequest;
import com.Kernova.ERP.web.dto.request.UpdateTaskRequest;
import com.Kernova.ERP.web.mapper.TaskMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final TaskMapper taskMapper;

    public TaskController(TaskService taskService, TaskMapper taskMapper) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
    }

    @PostMapping
    public ResponseEntity<TaskDto> createTask(@Valid @RequestBody CreateTaskRequest request) {
        Task created = taskService.createTask(
                request.getProjectId(),
                request.getEmployeeId(),
                request.getTitle(),
                request.getDescription(),
                request.getPriority(),
                request.getStatus(),
                request.getDeadline()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(taskMapper.toDto(created));
    }

    @GetMapping
    public ResponseEntity<List<TaskDto>> getAllTasks() {
        List<TaskDto> tasks = taskService.getAllTasks().stream().map(taskMapper::toDto).toList();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskDto> getTaskById(@PathVariable Long id) {
        Task task = taskService.getTaskById(id);
        return ResponseEntity.ok(taskMapper.toDto(task));
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<TaskDto>> getTasksByProject(@PathVariable Long projectId) {
        List<TaskDto> tasks = taskService.getTasksByProject(projectId).stream().map(taskMapper::toDto).toList();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<TaskDto>> getTasksByEmployee(@PathVariable Long employeeId) {
        List<TaskDto> tasks = taskService.getTasksByEmployee(employeeId).stream().map(taskMapper::toDto).toList();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TaskDto>> getTasksByStatus(@PathVariable String status) {
        List<TaskDto> tasks = taskService.getTasksByStatus(status).stream().map(taskMapper::toDto).toList();
        return ResponseEntity.ok(tasks);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> updateTask(@PathVariable Long id, @Valid @RequestBody UpdateTaskRequest request) {
        Task updated = taskService.updateTask(
                id,
                request.getProjectId(),
                request.getEmployeeId(),
                request.getTitle(),
                request.getDescription(),
                request.getPriority(),
                request.getStatus(),
                request.getDeadline()
        );
        return ResponseEntity.ok(taskMapper.toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
