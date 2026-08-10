package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.ProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaProjectRepository extends JpaRepository<ProjectEntity, Long> {

    @Query("SELECT p FROM ProjectEntity p WHERE " +
           "(:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:currentPhase IS NULL OR p.currentPhase = :currentPhase) AND " +
           "(:priority IS NULL OR p.priority = :priority)")
    List<ProjectEntity> searchAndFilter(@Param("name") String name,
                                        @Param("status") String status,
                                        @Param("currentPhase") String currentPhase,
                                        @Param("priority") String priority);
}
