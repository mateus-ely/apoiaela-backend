package br.com.apoiaela.supportrequests;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "support_requests")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class SupportRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long applicantId;
    @Enumerated(EnumType.STRING)
    private SupportArea area;
    private String city;
    private LocalDateTime createdAt;
    private Long volunteerId;
    private LocalDateTime acceptedAt;

    SupportRequest(Long applicantId, SupportArea area, String city) {
        this.applicantId = applicantId;
        this.area = area;
        this.city = city == null || city.isBlank() ? null : city.strip();
        this.createdAt = LocalDateTime.now();
    }
}
