package com.Kernova.ERP.service.Position;

import com.Kernova.ERP.domain.model.Position;
import com.Kernova.ERP.domain.repository.PostionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PositionService {

    private final PostionRepository postionRepository;

    public PositionService(PostionRepository postionRepository) {
        this.postionRepository = postionRepository;
    }

    public Position createPosition(Position position) {
        validatePosition(position);
        return postionRepository.save(position);
    }

    public List<Position> getAllPositions() {
        return postionRepository.findAll();
    }

    public Position getPositionById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Position ID cannot be null");
        }
        return postionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Position not found with ID: " + id));
    }

    public Position updatePosition(Long id, Position updatedposition) {
        validatePosition(updatedposition);
        Position existing = getPositionById(id);
        existing.setTitle(updatedposition.getTitle());
        return postionRepository.save(existing);
    }

    public void deletePosition(Long id) {
        getPositionById(id);
        postionRepository.deleteById(id);
    }

    private void validatePosition(Position position) {
        if (position == null) {
            throw new IllegalArgumentException("Position cannot be null");
        }
        if (position.getTitle() == null || position.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Position title cannot be null or blank");
        }
        if (position.getTitle().length() > 100) {
            throw new IllegalArgumentException("Position title must not exceed 100 characters");
        }
    }
}
