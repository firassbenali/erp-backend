package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Contact;
import com.Kernova.ERP.web.dto.ContactDto;
import org.springframework.stereotype.Component;

@Component
public class ContactMapper {

    public ContactDto toDto(Contact domain) {
        if (domain == null) return null;
        return ContactDto.builder()
                .idContact(domain.getIdContact())
                .clientId(domain.getClientId())
                .firstName(domain.getFirstName())
                .lastName(domain.getLastName())
                .position(domain.getPosition())
                .department(domain.getDepartment())
                .email(domain.getEmail())
                .phone(domain.getPhone())
                .mobile(domain.getMobile())
                .isPrimary(domain.isPrimary())
                .notes(domain.getNotes())
                .build();
    }

    public Contact toDomain(ContactDto dto) {
        if (dto == null) return null;
        return new Contact(
                dto.getIdContact(),
                dto.getClientId(),
                dto.getFirstName(),
                dto.getLastName(),
                dto.getPosition(),
                dto.getDepartment(),
                dto.getEmail(),
                dto.getPhone(),
                dto.getMobile(),
                dto.isPrimary(),
                dto.getNotes()
        );
    }
}
