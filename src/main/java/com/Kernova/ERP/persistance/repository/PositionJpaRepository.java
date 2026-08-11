package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.PositionEntity;
import org.springframework.data.jpa.repository.JpaRepository;


public interface PositionJpaRepository extends JpaRepository<PositionEntity, Long> {

}
