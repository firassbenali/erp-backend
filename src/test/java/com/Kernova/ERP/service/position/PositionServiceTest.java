package com.Kernova.ERP.service.position;

import com.Kernova.ERP.domain.model.Position;
import com.Kernova.ERP.domain.repository.PostionRepository;
import com.Kernova.ERP.service.Position.PositionService;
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
class PositionServiceTest {

    @Mock
    private PostionRepository postionRepository;

    @InjectMocks
    private PositionService positionService;

    private Position samplePosition;

    @BeforeEach
    void setUp() {
        samplePosition = new Position(1L, "Software Engineer");
    }

    @Test
    void testCreatePosition_Success() {
        when(postionRepository.save(any(Position.class))).thenReturn(samplePosition);

        Position created = positionService.createPosition(new Position(null, "Software Engineer"));

        assertNotNull(created);
        assertEquals(1L, created.getId());
        assertEquals("Software Engineer", created.getTitle());
        verify(postionRepository).save(any(Position.class));
    }

    @Test
    void testCreatePosition_InvalidTitle_ThrowsException() {
        Position blankPosition = new Position(null, "   ");
        assertThrows(IllegalArgumentException.class, () -> positionService.createPosition(blankPosition));
        assertThrows(IllegalArgumentException.class, () -> positionService.createPosition(null));
    }

    @Test
    void testGetPositionById_Success() {
        when(postionRepository.findById(1L)).thenReturn(Optional.of(samplePosition));

        Position found = positionService.getPositionById(1L);

        assertNotNull(found);
        assertEquals(1L, found.getId());
        assertEquals("Software Engineer", found.getTitle());
    }

    @Test
    void testGetPositionById_NotFound_ThrowsException() {
        when(postionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> positionService.getPositionById(99L));
    }

    @Test
    void testGetAllPositions() {
        when(postionRepository.findAll()).thenReturn(List.of(samplePosition));

        List<Position> list = positionService.getAllPositions();

        assertEquals(1, list.size());
        assertEquals("Software Engineer", list.get(0).getTitle());
    }

    @Test
    void testUpdatePosition_Success() {
        when(postionRepository.findById(1L)).thenReturn(Optional.of(samplePosition));
        when(postionRepository.save(any(Position.class))).thenReturn(new Position(1L, "Senior Engineer"));

        Position updated = positionService.updatePosition(1L, new Position(null, "Senior Engineer"));

        assertNotNull(updated);
        assertEquals("Senior Engineer", updated.getTitle());
    }

    @Test
    void testDeletePosition_Success() {
        when(postionRepository.findById(1L)).thenReturn(Optional.of(samplePosition));
        doNothing().when(postionRepository).deleteById(1L);

        positionService.deletePosition(1L);

        verify(postionRepository).deleteById(1L);
    }
}
