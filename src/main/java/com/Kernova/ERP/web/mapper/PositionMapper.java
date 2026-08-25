package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Position;
import com.Kernova.ERP.persistance.entity.PositionEntity;
import com.Kernova.ERP.web.dto.PositionDto;
import com.Kernova.ERP.web.dto.request.CreatePositionRequest;
import com.Kernova.ERP.web.dto.request.UpdatePositionRequest;
import org.springframework.stereotype.Component;

@Component
public class PositionMapper {

    public Position toDomain(PositionEntity positionEntity) {
        if (positionEntity == null) {
            return null;
        }
        Position position = new Position();
        position.setId(positionEntity.getId());
        position.setTitle(positionEntity.getTitle());
        return position;
    }

    public PositionEntity toEntity(Position position) {
        if (position == null) {
            return null;
        }
        PositionEntity positionEntity = new PositionEntity();
        positionEntity.setId(position.getId());
        positionEntity.setTitle(position.getTitle());
        return positionEntity;
    }

    public PositionDto toDto(Position position) {
        if (position == null) {
            return null;
        }
        return new PositionDto(position.getId(), position.getTitle());
    }

    public Position toDomain(CreatePositionRequest request) {
        if (request == null) {
            return null;
        }
        Position position = new Position();
        position.setTitle(request.getTitle());
        return position;
    }

    public Position toDomain(UpdatePositionRequest request) {
        if (request == null) {
            return null;
        }
        Position position = new Position();
        position.setTitle(request.getTitle());
        return position;
    }
}
