package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.ResourceAllocation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ResourceAllocationRepository {

    ResourceAllocation save(ResourceAllocation allocation);

    Optional<ResourceAllocation> findById(Long id);

    List<ResourceAllocation> findAll();

    List<ResourceAllocation> findByEmployeeId(Long employeeId);

    List<ResourceAllocation> findByProjectId(Long projectId);

    List<ResourceAllocation> findByEmployeeIdAndProjectId(Long employeeId, Long projectId);

    List<ResourceAllocation> findOverlappingAllocations(Long employeeId, LocalDate startDate, LocalDate endDate, Long excludeId);

    List<ResourceAllocation> findActiveByEmployeeId(Long employeeId, LocalDate date);

    List<ResourceAllocation> findByStatus(String status);

    void deleteById(Long id);

    boolean existsByEmployeeIdAndProjectIdAndDateOverlap(Long employeeId, Long projectId, LocalDate startDate, LocalDate endDate, Long excludeId);
}