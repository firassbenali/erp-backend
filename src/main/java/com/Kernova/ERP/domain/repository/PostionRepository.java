package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Position;

import  java.util.List;
import  java.util.Optional;

public interface PostionRepository {

    Position save(Position position);

    List<Position> findAll();

    Optional<Position> findById(long id);

    void deleteById(long id);
}
