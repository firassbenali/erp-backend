package com.Kernova.ERP.service.employee;

import com.Kernova.ERP.domain.model.Department;
import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.Position;
import com.Kernova.ERP.domain.model.User;
import com.Kernova.ERP.domain.repository.DepartementRepository;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.domain.repository.PostionRepository;
import com.Kernova.ERP.domain.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final DepartementRepository departementRepository;
    private final PostionRepository postionRepository;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            DepartementRepository departementRepository,
            PostionRepository postionRepository) {
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.departementRepository = departementRepository;
        this.postionRepository = postionRepository;
    }

    public Employee createEmployee(Long userId, Long departmentId, Long positionId, String phone, LocalDate hireDate, String availability) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID must be provided");
        }
        if (departmentId == null) {
            throw new IllegalArgumentException("Department ID must be provided");
        }
        if (positionId == null) {
            throw new IllegalArgumentException("Position ID must be provided");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        Department department = departementRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("Department not found with ID: " + departmentId));

        Position position = postionRepository.findById(positionId)
                .orElseThrow(() -> new IllegalArgumentException("Position not found with ID: " + positionId));

        validateEmployeeDetails(phone, availability);

        Employee employee = new Employee();
        employee.setUser(user);
        employee.setDepartment(department);
        employee.setPosition(position);
        employee.setPhone(phone);
        employee.setHireDate(hireDate);
        employee.setAvailability(availability);

        return employeeRepository.save(employee);
    }

    public List<Employee> getAllEmployees() {
        syncEmployeeAccounts();
        return employeeRepository.findAll();
    }

    public void syncEmployeeAccounts() {
        try {
            List<User> allUsers = userRepository.findAll();
            for (User user : allUsers) {
                if (user != null && user.getRole() != null) {
                    String roleName = user.getRole().getName();
                    if (roleName != null && (roleName.equalsIgnoreCase("EMPLOYEE") || roleName.equalsIgnoreCase("ROLE_EMPLOYEE"))) {
                        if (!employeeRepository.existsByUserId(user.getId())) {
                            Employee emp = new Employee();
                            emp.setUser(user);
                            emp.setHireDate(LocalDate.now());
                            emp.setAvailability("AVAILABLE");
                            employeeRepository.save(emp);
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Log or ignore if sync fails
        }
    }

    public Employee getEmployeeById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Employee ID cannot be null");
        }
        return employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + id));
    }

    public List<Employee> getEmployeesByDepartment(Long departmentId) {
        if (departmentId == null) {
            throw new IllegalArgumentException("Department ID cannot be null");
        }
        return employeeRepository.findByDepartmentId(departmentId);
    }

    public List<Employee> getEmployeesByPosition(Long positionId) {
        if (positionId == null) {
            throw new IllegalArgumentException("Position ID cannot be null");
        }
        return employeeRepository.findByPositionId(positionId);
    }

    public Employee updateEmployee(Long id, Long departmentId, Long positionId, String phone, LocalDate hireDate, String availability) {
        Employee existing = getEmployeeById(id);

        if (departmentId != null) {
            Department department = departementRepository.findById(departmentId)
                    .orElseThrow(() -> new IllegalArgumentException("Department not found with ID: " + departmentId));
            existing.setDepartment(department);
        }

        if (positionId != null) {
            Position position = postionRepository.findById(positionId)
                    .orElseThrow(() -> new IllegalArgumentException("Position not found with ID: " + positionId));
            existing.setPosition(position);
        }

        validateEmployeeDetails(phone, availability);

        existing.setPhone(phone);
        existing.setHireDate(hireDate);
        existing.setAvailability(availability);

        return employeeRepository.save(existing);
    }

    public void deleteEmployee(Long id) {
        getEmployeeById(id);
        employeeRepository.deleteById(id);
    }

    private void validateEmployeeDetails(String phone, String availability) {
        if (phone != null && phone.length() > 20) {
            throw new IllegalArgumentException("Phone number must not exceed 20 characters");
        }
        if (availability != null && availability.length() > 30) {
            throw new IllegalArgumentException("Availability must not exceed 30 characters");
        }
    }
}
