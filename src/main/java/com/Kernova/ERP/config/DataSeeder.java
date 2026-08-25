package com.Kernova.ERP.config;

import com.Kernova.ERP.domain.model.PerformanceCriterion;
import com.Kernova.ERP.domain.repository.PerformanceCriterionRepository;
import com.Kernova.ERP.persistance.entity.RoleEntity;
import com.Kernova.ERP.persistance.repository.JpaRoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    public CommandLineRunner seedRoles(JpaRoleRepository roleRepository) {
        return args -> {
            seedRole(roleRepository, "ADMIN");
            seedRole(roleRepository, "EMPLOYEE");
        };
    }

    @Bean
    public CommandLineRunner seedPerformanceCriteria(PerformanceCriterionRepository criterionRepository) {
        return args -> {
            if (!criterionRepository.findAll().isEmpty()) {
                return;
            }
            String[][] defaults = {
                    {"Productivity", "Volume of work delivered within the period", "2"},
                    {"Quality of work", "Accuracy, completeness and standards compliance", "2"},
                    {"Teamwork", "Collaboration and support towards colleagues", "1.5"},
                    {"Communication", "Clarity, listening and information sharing", "1"},
                    {"Reliability", "Punctuality, commitment and consistency", "1.5"},
                    {"Technical skills", "Mastery of tools and technologies for the role", "2"},
                    {"Leadership", "Initiative, mentoring and decision making", "1"},
                    {"Problem solving", "Analyzing issues and proposing solutions", "1"}
            };
            for (String[] row : defaults) {
                criterionRepository.save(new PerformanceCriterion(
                        null, row[0], row[1], Double.parseDouble(row[2]), true));
                log.info("Seeded performance criterion: {}", row[0]);
            }
        };
    }

    private void seedRole(JpaRoleRepository roleRepository, String name) {
        if (roleRepository.findByName(name).isEmpty()) {
            roleRepository.save(new RoleEntity(0, name));
            log.info("Seeded role: {}", name);
        }
    }
}
