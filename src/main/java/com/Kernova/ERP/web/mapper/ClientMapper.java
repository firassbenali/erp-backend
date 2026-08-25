package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Client;
import com.Kernova.ERP.domain.model.Contact;
import com.Kernova.ERP.web.dto.ClientDto;
import com.Kernova.ERP.web.dto.ContactDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ClientMapper {

    private final ContactMapper contactMapper;

    public ClientMapper(ContactMapper contactMapper) {
        this.contactMapper = contactMapper;
    }

    public ClientDto toDto(Client domain) {
        if (domain == null) return null;
        List<ContactDto> contactDtos = null;
        if (domain.getContacts() != null) {
            contactDtos = domain.getContacts().stream()
                    .map(contactMapper::toDto)
                    .collect(Collectors.toList());
        }

        return ClientDto.builder()
                .idClient(domain.getIdClient())
                .userId(domain.getUserId())
                .reference(domain.getReference())
                .companyName(domain.getCompanyName())
                .logo(domain.getLogo())
                .sector(domain.getSector())
                .website(domain.getWebsite())
                .email(domain.getEmail())
                .phone(domain.getPhone())
                .fax(domain.getFax())
                .address(domain.getAddress())
                .city(domain.getCity())
                .postalCode(domain.getPostalCode())
                .country(domain.getCountry())
                .source(domain.getSource())
                .description(domain.getDescription())
                .score(domain.getScore())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .contacts(contactDtos)
                .build();
    }

    public Client toDomain(ClientDto dto) {
        if (dto == null) return null;
        List<Contact> contacts = null;
        if (dto.getContacts() != null) {
            contacts = dto.getContacts().stream()
                    .map(contactMapper::toDomain)
                    .collect(Collectors.toList());
        }

        return new Client(
                dto.getIdClient(),
                dto.getUserId(),
                dto.getReference(),
                dto.getCompanyName(),
                dto.getLogo(),
                dto.getSector(),
                dto.getWebsite(),
                dto.getEmail(),
                dto.getPhone(),
                dto.getFax(),
                dto.getAddress(),
                dto.getCity(),
                dto.getPostalCode(),
                dto.getCountry(),
                dto.getSource(),
                dto.getDescription(),
                dto.getScore(),
                dto.getCreatedAt(),
                dto.getUpdatedAt(),
                contacts
        );
    }
}
