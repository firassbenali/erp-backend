package com.Kernova.ERP.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientDto {
    private Long idClient;
    private Long userId;
    private String reference;
    private String companyName;
    private String logo;
    private String sector;
    private String website;
    private String email;
    private String phone;
    private String fax;
    private String address;
    private String city;
    private String postalCode;
    private String country;
    private String source;
    private String description;
    private Integer score;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ContactDto> contacts;

    // Only used during client creation — not persisted directly
    private String initialPassword;
}
