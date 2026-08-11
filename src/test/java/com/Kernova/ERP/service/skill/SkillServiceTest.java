package com.Kernova.ERP.service.skill;

import com.Kernova.ERP.domain.model.Skill;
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
class SkillServiceTest {

    @Mock
    private SkillRepository skillRepository;

    @InjectMocks
    private SkillService skillService;

    private Skill sampleSkill;

    @BeforeEach
    void setUp() {
        sampleSkill = new Skill(1L, "Java");
    }

    @Test
    void testCreateSkill_Success() {
        when(skillRepository.existsByName("Java")).thenReturn(false);
        when(skillRepository.save(any(Skill.class))).thenReturn(sampleSkill);

        Skill created = skillService.createSkill(new Skill(null, "Java"));

        assertNotNull(created);
        assertEquals(1L, created.getId());
        assertEquals("Java", created.getName());
    }

    @Test
    void testCreateSkill_DuplicateName_ThrowsException() {
        when(skillRepository.existsByName("Java")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                skillService.createSkill(new Skill(null, "Java"))
        );
    }

    @Test
    void testGetSkillById_Success() {
        when(skillRepository.findById(1L)).thenReturn(Optional.of(sampleSkill));

        Skill found = skillService.getSkillById(1L);

        assertNotNull(found);
        assertEquals("Java", found.getName());
    }

    @Test
    void testGetSkillById_NotFound_ThrowsException() {
        when(skillRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> skillService.getSkillById(99L));
    }

    @Test
    void testGetAllSkills() {
        when(skillRepository.findAll()).thenReturn(List.of(sampleSkill));

        List<Skill> list = skillService.getAllSkills();

        assertEquals(1, list.size());
    }

    @Test
    void testUpdateSkill_Success() {
        when(skillRepository.findById(1L)).thenReturn(Optional.of(sampleSkill));
        when(skillRepository.existsByName("Spring Boot")).thenReturn(false);
        when(skillRepository.save(any(Skill.class))).thenReturn(new Skill(1L, "Spring Boot"));

        Skill updated = skillService.updateSkill(1L, new Skill(null, "Spring Boot"));

        assertNotNull(updated);
        assertEquals("Spring Boot", updated.getName());
    }

    @Test
    void testDeleteSkill_Success() {
        when(skillRepository.findById(1L)).thenReturn(Optional.of(sampleSkill));
        doNothing().when(skillRepository).deleteById(1L);

        skillService.deleteSkill(1L);

        verify(skillRepository).deleteById(1L);
    }
}
