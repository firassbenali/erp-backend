package com.Kernova.ERP.service.employee;

import com.Kernova.ERP.domain.model.Department;
import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.Position;
import com.Kernova.ERP.domain.model.User;
import com.Kernova.ERP.domain.repository.DepartementRepository;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.domain.repository.PostionRepository;
import com.Kernova.ERP.domain.repository.UserRepository;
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
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DepartementRepository departementRepository;

    @Mock
    private PostionRepository postionRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private User sampleUser;
    private Department sampleDepartment;
    private Position samplePosition;
    private Employee sampleEmployee;

    @BeforeEach
    void setUp() {
        sampleUser = new User();
        sampleUser.setId(1L);
        sampleUser.setUsername("john_doe");
        sampleUser.setEmail("john@example.com");

        sampleDepartment = new Department(10L, "Engineering");
        samplePosition = new Position(20L, "Developer");

        sampleEmployee = new Employee(100L, sampleUser, sampleDepartment, samplePosition, "1234567890", LocalDate.now(), "FULL_TIME");
    }

    @Test
    void testCreateEmployee_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(departementRepository.findById(10L)).thenReturn(Optional.of(sampleDepartment));
        when(postionRepository.findById(20L)).thenReturn(Optional.of(samplePosition));
        when(employeeRepository.save(any(Employee.class))).thenReturn(sampleEmployee);

        Employee created = employeeService.createEmployee(1L, 10L, 20L, "1234567890", LocalDate.now(), "FULL_TIME");

        assertNotNull(created);
        assertEquals(100L, created.getId());
        assertEquals(sampleUser, created.getUser());
        assertEquals(sampleDepartment, created.getDepartment());
        assertEquals(samplePosition, created.getPosition());
    }

    @Test
    void testCreateEmployee_UserNotFound_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                employeeService.createEmployee(99L, 10L, 20L, "1234567890", LocalDate.now(), "FULL_TIME")
        );
    }

    @Test
    void testCreateEmployee_DepartmentNotFound_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(departementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                employeeService.createEmployee(1L, 99L, 20L, "1234567890", LocalDate.now(), "FULL_TIME")
        );
    }

    @Test
    void testCreateEmployee_PositionNotFound_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(departementRepository.findById(10L)).thenReturn(Optional.of(sampleDepartment));
        when(postionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                employeeService.createEmployee(1L, 10L, 99L, "1234567890", LocalDate.now(), "FULL_TIME")
        );
    }

    @Test
    void testGetEmployeeById_Success() {
        when(employeeRepository.findById(100L)).thenReturn(Optional.of(sampleEmployee));

        Employee found = employeeService.getEmployeeById(100L);

        assertNotNull(found);
        assertEquals(100L, found.getId());
    }

    @Test
    void testGetEmployeeById_NotFound_ThrowsException() {
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> employeeService.getEmployeeById(999L));
    }

    @Test
    void testGetEmployeesByDepartment() {
        when(employeeRepository.findByDepartmentId(10L)).thenReturn(List.of(sampleEmployee));

        List<Employee> list = employeeService.getEmployeesByDepartment(10L);

        assertEquals(1, list.size());
    }

    @Test
    void testGetEmployeesByPosition() {
        when(employeeRepository.findByPositionId(20L)).thenReturn(List.of(sampleEmployee));

        List<Employee> list = employeeService.getEmployeesByPosition(20L);

        assertEquals(1, list.size());
    }

    @Test
    void testUpdateEmployee_Success() {
        when(employeeRepository.findById(100L)).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(sampleEmployee);

        Employee updated = employeeService.updateEmployee(100L, null, null, "9876543210", LocalDate.now(), "PART_TIME");

        assertNotNull(updated);
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void testDeleteEmployee_Success() {
        when(employeeRepository.findById(100L)).thenReturn(Optional.of(sampleEmployee));
        doNothing().when(employeeRepository).deleteById(100L);

        employeeService.deleteEmployee(100L);

        verify(employeeRepository).deleteById(100L);
    }
}
