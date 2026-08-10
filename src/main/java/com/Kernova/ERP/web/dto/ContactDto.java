package com.Kernova.ERP.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactDto {
    private Long idContact;
    private Long clientId;
    private String firstName;
    private String lastName;
    private String position;
    private String department;
    private String email;
    private String phone;
    private String mobile;
    private boolean isPrimary;
    private String notes;
}
