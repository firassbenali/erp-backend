package com.Kernova.ERP.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Client {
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
    private List<Contact> contacts = new ArrayList<>();

    public Client() {}

    public Client(Long idClient, Long userId, String reference, String companyName, String logo, String sector, String website, String email, String phone, String fax, String address, String city, String postalCode, String country, String source, String description, Integer score, LocalDateTime createdAt, LocalDateTime updatedAt, List<Contact> contacts) {
        this.idClient = idClient;
        this.userId = userId;
        this.reference = reference;
        this.companyName = companyName;
        this.logo = logo;
        this.sector = sector;
        this.website = website;
        this.email = email;
        this.phone = phone;
        this.fax = fax;
        this.address = address;
        this.city = city;
        this.postalCode = postalCode;
        this.country = country;
        this.source = source;
        this.description = description;
        this.score = score;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        if (contacts != null) {
            this.contacts = contacts;
        }
    }

    public Long getIdClient() { return idClient; }
    public void setIdClient(Long idClient) { this.idClient = idClient; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getLogo() { return logo; }
    public void setLogo(String logo) { this.logo = logo; }

    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getFax() { return fax; }
    public void setFax(String fax) { this.fax = fax; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<Contact> getContacts() { return contacts; }
    public void setContacts(List<Contact> contacts) { this.contacts = contacts; }
}
