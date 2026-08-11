package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Position;
import com.Kernova.ERP.domain.repository.PostionRepository;
import com.Kernova.ERP.web.mapper.PositionMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PositionRepositoryImpl implements PostionRepository {

    private final PositionJpaRepository positionJpaRepository;
    private final PositionMapper positionMapper;

    public PositionRepositoryImpl(PositionJpaRepository positionJpaRepository, PositionMapper positionMapper) {
        this.positionJpaRepository = positionJpaRepository;
        this.positionMapper = positionMapper;
    }

    @Override
    public Position save(Position position) {
        return positionMapper.toDomain(
                positionJpaRepository.save(
                        positionMapper.toEntity(position)
                )
        );
    }

    @Override
    public List<Position> findAll() {
        return positionJpaRepository.findAll()
                .stream()
                .map(positionMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Position> findById(long id) {
        return positionJpaRepository.findById(id)
                .map(positionMapper::toDomain);
    }

    @Override
    public void deleteById(long id) {
        positionJpaRepository.deleteById(id);
    }
}
