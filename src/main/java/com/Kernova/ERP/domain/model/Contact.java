package com.Kernova.ERP.domain.model;

public class Contact {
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

    public Contact() {}

    public Contact(Long idContact, Long clientId, String firstName, String lastName, String position, String department, String email, String phone, String mobile, boolean isPrimary, String notes) {
        this.idContact = idContact;
        this.clientId = clientId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.position = position;
        this.department = department;
        this.email = email;
        this.phone = phone;
        this.mobile = mobile;
        this.isPrimary = isPrimary;
        this.notes = notes;
    }

    public Long getIdContact() { return idContact; }
    public void setIdContact(Long idContact) { this.idContact = idContact; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public boolean isPrimary() { return isPrimary; }
    public void setPrimary(boolean primary) { isPrimary = primary; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
