package br.com.apoiaela.volunteers;

import br.com.apoiaela.supportrequests.SupportArea;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "volunteer_profiles")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class VolunteerProfile {
    @Id
    private Long accountId;
    @Enumerated(EnumType.STRING)
    private SupportArea area;
    private String registration;
    @Enumerated(EnumType.STRING)
    private VolunteerStatus status;
    private Long reviewedBy;
    private LocalDateTime reviewedAt;

    VolunteerProfile(Long accountId, SupportArea area, String registration) {
        this.accountId = accountId;
        this.area = area;
        this.registration = registration.strip();
        this.status = VolunteerStatus.PENDING;
    }
}
