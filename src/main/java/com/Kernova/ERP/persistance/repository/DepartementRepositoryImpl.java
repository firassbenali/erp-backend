package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Department;
import com.Kernova.ERP.domain.repository.DepartementRepository;
import com.Kernova.ERP.web.mapper.DepartmentMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DepartementRepositoryImpl implements DepartementRepository {

    private final DepartementJpaRepository jpaRepository;
    private final DepartmentMapper mapper;

    public DepartementRepositoryImpl(
            DepartementJpaRepository jpaRepository,
            DepartmentMapper mapper) {

        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Department save(Department department) {

        return mapper.toDomain(
                jpaRepository.save(
                        mapper.toEntity(department)
                )
        );
    }

    @Override
    public List<Department> findAll() {

        return jpaRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Department> findById(Long id) {

        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {

        jpaRepository.deleteById(id);
    }
}