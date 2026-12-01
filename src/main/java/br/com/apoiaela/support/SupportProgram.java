
package br.com.apoiaela.support;

<<<<<<< HEAD
import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.support.enums.SupportType;
import br.com.apoiaela.support.enums.CoverageType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

=======
import br.com.apoiaela.categories.Category;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
<<<<<<< HEAD
@NoArgsConstructor
>>>>>>> 3f2ba47 (feat - add offersVersion, attributes classes and enums)
=======
@NoArgsConstructor @AllArgsConstructor
>>>>>>> ebba2f8 (fix - adjust for pr)
@Entity
@Table(name = "support_programs")
public class SupportProgram {

    @Id
<<<<<<< HEAD
<<<<<<< HEAD
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 150)
    private String institution;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SupportType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CoverageType coverageType;

    @Column(length = 100)
    private String city;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String eligibilityCriteria;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String accessInstructions;

    @Column(length = 20)
    private String phone;

    @Column(length = 20)
    private String whatsapp;

    @Column(length = 150)
    private String email;

    @Column(length = 500)
    private String website;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public SupportProgram() {
    }

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
<<<<<<< HEAD

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getInstitution() {
        return institution;
    }

    public void setInstitution(String institution) {
        this.institution = institution;
    }

    public SupportType getType() {
        return type;
    }

    public void setType(SupportType type) {
        this.type = type;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public CoverageType getCoverageType() {
        return coverageType;
    }

    public void setCoverageType(CoverageType coverageType) {
        this.coverageType = coverageType;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getEligibilityCriteria() {
        return eligibilityCriteria;
    }

    public void setEligibilityCriteria(String eligibilityCriteria) {
        this.eligibilityCriteria = eligibilityCriteria;
    }

    public String getAccessInstructions() {
        return accessInstructions;
    }

    public void setAccessInstructions(String accessInstructions) {
        this.accessInstructions = accessInstructions;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getWhatsapp() {
        return whatsapp;
    }

    public void setWhatsapp(String whatsapp) {
        this.whatsapp = whatsapp;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
=======
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
=======
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
>>>>>>> ebba2f8 (fix - adjust for pr)

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 150)
    private String institution;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SupportType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CoverageType coverageType;

    @Column(length = 100)
    private String city;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String eligibilityCriteria;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String accessInstructions;

    @Column(length = 20)
    private String phone;

    @Column(length = 20)
    private String whatsapp;

    @Column(length = 150)
    private String email;

    @Column(length = 500)
    private String website;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
<<<<<<< HEAD
}
>>>>>>> 3f2ba47 (feat - add offersVersion, attributes classes and enums)
=======

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
>>>>>>> ebba2f8 (fix - adjust for pr)
=======
}
>>>>>>> df4cd4f (test - add domain persistence tests)
