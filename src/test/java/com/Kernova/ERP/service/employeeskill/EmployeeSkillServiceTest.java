package com.Kernova.ERP.service.employeeskill;

import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.EmployeeSkill;
import com.Kernova.ERP.domain.model.Skill;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.domain.repository.EmployeeSkillRepository;
import com.Kernova.ERP.domain.repository.SkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeSkillServiceTest {

    @Mock
    private EmployeeSkillRepository employeeSkillRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private SkillRepository skillRepository;

    @InjectMocks
    private EmployeeSkillService employeeSkillService;

    private Employee sampleEmployee;
    private Skill sampleSkill;
    private EmployeeSkill sampleEmployeeSkill;

    @BeforeEach
    void setUp() {
        sampleEmployee = new Employee();
        sampleEmployee.setId(10L);

        sampleSkill = new Skill(5L, "Java");

        sampleEmployeeSkill = new EmployeeSkill(10L, 5L, "Java", "INTERMEDIATE");
    }

    @Test
    void testAssignSkill_Success() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));
        when(skillRepository.findById(5L)).thenReturn(Optional.of(sampleSkill));
        when(employeeSkillRepository.existsByEmployeeIdAndSkillId(10L, 5L)).thenReturn(false);
        when(employeeSkillRepository.save(any(EmployeeSkill.class))).thenReturn(sampleEmployeeSkill);

        EmployeeSkill result = employeeSkillService.assignSkill(10L, 5L, "INTERMEDIATE");

        assertNotNull(result);
        assertEquals(10L, result.getEmployeeId());
        assertEquals(5L, result.getSkillId());
        assertEquals("INTERMEDIATE", result.getLevel());
    }

    @Test
    void testAssignSkill_EmployeeNotFound_ThrowsException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                employeeSkillService.assignSkill(99L, 5L, "INTERMEDIATE")
        );
    }

    @Test
    void testAssignSkill_SkillNotFound_ThrowsException() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));
        when(skillRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                employeeSkillService.assignSkill(10L, 99L, "INTERMEDIATE")
        );
    }

    @Test
    void testAssignSkill_Duplicate_ThrowsException() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));
        when(skillRepository.findById(5L)).thenReturn(Optional.of(sampleSkill));
        when(employeeSkillRepository.existsByEmployeeIdAndSkillId(10L, 5L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                employeeSkillService.assignSkill(10L, 5L, "INTERMEDIATE")
        );
    }

    @Test
    void testGetSkillsByEmployeeId_Success() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));
        when(employeeSkillRepository.findByEmployeeId(10L)).thenReturn(List.of(sampleEmployeeSkill));

        List<EmployeeSkill> list = employeeSkillService.getSkillsByEmployeeId(10L);

        assertEquals(1, list.size());
        assertEquals("INTERMEDIATE", list.get(0).getLevel());
    }

    @Test
    void testUpdateSkillLevel_Success() {
        when(employeeSkillRepository.findByEmployeeIdAndSkillId(10L, 5L)).thenReturn(Optional.of(sampleEmployeeSkill));
        when(employeeSkillRepository.save(any(EmployeeSkill.class))).thenReturn(new EmployeeSkill(10L, 5L, "Java", "ADVANCED"));

        EmployeeSkill updated = employeeSkillService.updateSkillLevel(10L, 5L, "ADVANCED");

        assertNotNull(updated);
        assertEquals("ADVANCED", updated.getLevel());
    }

    @Test
    void testRemoveSkillFromEmployee_Success() {
        when(employeeSkillRepository.findByEmployeeIdAndSkillId(10L, 5L)).thenReturn(Optional.of(sampleEmployeeSkill));
        doNothing().when(employeeSkillRepository).deleteByEmployeeIdAndSkillId(10L, 5L);

        employeeSkillService.removeSkillFromEmployee(10L, 5L);

        verify(employeeSkillRepository).deleteByEmployeeIdAndSkillId(10L, 5L);
    }
}
