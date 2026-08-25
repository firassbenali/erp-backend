package com.Kernova.ERP.service.task;

import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.Project;
import com.Kernova.ERP.domain.model.Task;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.domain.repository.ProjectRepository;
import com.Kernova.ERP.domain.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private TaskService taskService;

    private Project sampleProject;
    private Employee sampleEmployee;
    private Task sampleTask;

    @BeforeEach
    void setUp() {
        sampleProject = new Project();
        sampleProject.setId(1L);
        sampleProject.setName("ERP project");
        sampleEmployee = new Employee();
        sampleEmployee.setId(2L);
        sampleTask = new Task(10L, sampleProject, sampleEmployee, "Implement Login", "Login feature", "HIGH", "TODO", LocalDate.now().plusDays(7));
    }

    @Test
    void testCreateTask_Success() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject));
        when(employeeRepository.findById(2L)).thenReturn(Optional.of(sampleEmployee));
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        Task created = taskService.createTask(1L, 2L, "Implement Login", "Login feature", "HIGH", "TODO", LocalDate.now().plusDays(7));

        assertNotNull(created);
        assertEquals(10L, created.getId());
        assertEquals("Implement Login", created.getTitle());
        assertEquals("HIGH", created.getPriority());
        assertEquals("TODO", created.getStatus());
    }

    @Test
    void testCreateTask_NoProjectNoEmployee_Success() {
        when(taskRepository.save(any(Task.class))).thenReturn(new Task(11L, null, null, "Generic Task", null, null, null, null));

        Task created = taskService.createTask(null, null, "Generic Task", null, null, null, null);

        assertNotNull(created);
        assertNull(created.getProject());
        assertNull(created.getEmployee());
    }

    @Test
    void testCreateTask_ProjectNotFound_ThrowsException() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                taskService.createTask(99L, null, "Task", null, null, null, null)
        );
    }

    @Test
    void testCreateTask_EmployeeNotFound_ThrowsException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                taskService.createTask(null, 99L, "Task", null, null, null, null)
        );
    }

    @Test
    void testCreateTask_BlankTitle_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                taskService.createTask(null, null, "  ", null, null, null, null)
        );
    }

    @Test
    void testGetTaskById_Success() {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(sampleTask));

        Task found = taskService.getTaskById(10L);

        assertNotNull(found);
        assertEquals(10L, found.getId());
    }

    @Test
    void testGetTaskById_NotFound_ThrowsException() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> taskService.getTaskById(99L));
    }

    @Test
    void testGetAllTasks() {
        when(taskRepository.findAll()).thenReturn(List.of(sampleTask));

        List<Task> list = taskService.getAllTasks();

        assertEquals(1, list.size());
    }

    @Test
    void testGetTasksByProject() {
        when(taskRepository.findByProjectId(1L)).thenReturn(List.of(sampleTask));

        List<Task> list = taskService.getTasksByProject(1L);

        assertEquals(1, list.size());
    }

    @Test
    void testGetTasksByEmployee() {
        when(taskRepository.findByEmployeeId(2L)).thenReturn(List.of(sampleTask));

        List<Task> list = taskService.getTasksByEmployee(2L);

        assertEquals(1, list.size());
    }

    @Test
    void testGetTasksByStatus() {
        when(taskRepository.findByStatus("TODO")).thenReturn(List.of(sampleTask));

        List<Task> list = taskService.getTasksByStatus("TODO");

        assertEquals(1, list.size());
    }

    @Test
    void testUpdateTask_Success() {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(sampleTask));
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        Task updated = taskService.updateTask(10L, null, null, "Updated Title", null, "LOW", "DONE", null);

        assertNotNull(updated);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void testDeleteTask_Success() {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(sampleTask));
        doNothing().when(taskRepository).deleteById(10L);

        taskService.deleteTask(10L);

        verify(taskRepository).deleteById(10L);
    }
}
