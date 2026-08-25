package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.Project;
import com.Kernova.ERP.domain.model.ResourceAllocation;
import com.Kernova.ERP.domain.repository.ResourceAllocationRepository;
import com.Kernova.ERP.persistance.entity.EmployeeEntity;
import com.Kernova.ERP.persistance.entity.ProjectEntity;
import com.Kernova.ERP.persistance.entity.ResourceAllocationEntity;
import com.Kernova.ERP.web.mapper.ResourceAllocationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class ResourceAllocationRepositoryImpl implements ResourceAllocationRepository {

    private final ResourceAllocationJpaRepository jpaRepository;
    private final ResourceAllocationMapper mapper;

    @Override
    public ResourceAllocation save(ResourceAllocation allocation) {
        ResourceAllocationEntity entity = mapper.toEntity(allocation);
        ResourceAllocationEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<ResourceAllocation> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<ResourceAllocation> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ResourceAllocation> findByEmployeeId(Long employeeId) {
        return jpaRepository.findByEmployeeId(employeeId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ResourceAllocation> findByProjectId(Long projectId) {
        return jpaRepository.findByProjectId(projectId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ResourceAllocation> findByEmployeeIdAndProjectId(Long employeeId, Long projectId) {
        return jpaRepository.findByEmployeeIdAndProjectId(employeeId, projectId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ResourceAllocation> findOverlappingAllocations(Long employeeId, LocalDate startDate, LocalDate endDate, Long excludeId) {
        return jpaRepository.findOverlappingAllocations(employeeId, startDate, endDate, excludeId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ResourceAllocation> findActiveByEmployeeId(Long employeeId, LocalDate date) {
        return jpaRepository.findActiveByEmployeeId(employeeId, date).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ResourceAllocation> findByStatus(String status) {
        return jpaRepository.findByStatus(status).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByEmployeeIdAndProjectIdAndDateOverlap(Long employeeId, Long projectId, LocalDate startDate, LocalDate endDate, Long excludeId) {
        return jpaRepository.existsByEmployeeIdAndProjectIdAndDateOverlap(employeeId, projectId, startDate, endDate, excludeId);
    }
}