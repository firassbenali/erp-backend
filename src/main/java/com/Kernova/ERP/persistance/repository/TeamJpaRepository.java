package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.TeamEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamJpaRepository extends JpaRepository<TeamEntity, Long> {
}
