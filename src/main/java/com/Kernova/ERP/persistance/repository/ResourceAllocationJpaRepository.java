package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.ResourceAllocationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ResourceAllocationJpaRepository extends JpaRepository<ResourceAllocationEntity, Long> {

    List<ResourceAllocationEntity> findByEmployeeId(Long employeeId);

    List<ResourceAllocationEntity> findByProjectId(Long projectId);

    List<ResourceAllocationEntity> findByEmployeeIdAndProjectId(Long employeeId, Long projectId);

    List<ResourceAllocationEntity> findByStatus(String status);

    @Query("""
        SELECT ra FROM ResourceAllocationEntity ra
        WHERE ra.employee.id = :employeeId
        AND ra.startDate <= :endDate
        AND ra.endDate >= :startDate
        AND (:excludeId IS NULL OR ra.id != :excludeId)
        AND ra.status = 'ACTIVE'
        """)
    List<ResourceAllocationEntity> findOverlappingAllocations(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("excludeId") Long excludeId);

    @Query("""
        SELECT ra FROM ResourceAllocationEntity ra
        WHERE ra.employee.id = :employeeId
        AND ra.startDate <= :date
        AND ra.endDate >= :date
        AND ra.status = 'ACTIVE'
        """)
    List<ResourceAllocationEntity> findActiveByEmployeeId(
            @Param("employeeId") Long employeeId,
            @Param("date") LocalDate date);

    @Query("""
        SELECT COUNT(ra) > 0 FROM ResourceAllocationEntity ra
        WHERE ra.employee.id = :employeeId
        AND ra.project.id = :projectId
        AND ra.startDate <= :endDate
        AND ra.endDate >= :startDate
        AND (:excludeId IS NULL OR ra.id != :excludeId)
        AND ra.status = 'ACTIVE'
        """)
    boolean existsByEmployeeIdAndProjectIdAndDateOverlap(
            @Param("employeeId") Long employeeId,
            @Param("projectId") Long projectId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("excludeId") Long excludeId);
}