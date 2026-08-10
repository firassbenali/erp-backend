package com.Kernova.ERP.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentDto {
    private Long idDocument;
    private Long clientId;
    private Long uploadedBy;
    private String title;
    private String category;
    private String fileName;
    private String filePath;
    private String fileType;
    private String version;
    private String description;
    private LocalDateTime uploadedAt;
}
