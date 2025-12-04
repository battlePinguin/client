package globus_lab_bank.client_service.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

// не забыть позже добавить связь с Client через @ManyToOne с полем client_id

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table (name = "passport")
public class Passport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column (name = "id", nullable = false, unique = true)
    private UUID id;

    @Column (name = "client_id", nullable = false)
    private UUID clientId;

    @Column (name = "issued_by", nullable = false, length = 200)
    private String issuedBy;
    @Column (name = "series", nullable = false, length = 20)
    private String series;
    @Column (name = "number", nullable = false, length = 20)
    private String number;
    @Column (name = "division_code", nullable = false, length = 20)
    private String divisionCode;

    @Column (name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;
    @Column (name = "date_of_issue", nullable = false)
    private LocalDate dateOfIssue;

    @Column (name = "create_date_time", nullable = false)
    private LocalDateTime createDateTime;
    @Column (name = "update_date_time", nullable = false)
    private LocalDateTime updateDateTime;

    @Column (name = "is_active")
    private Boolean isActive;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createDateTime = now;
        this.updateDateTime = now;
        if (this.isActive == null) {
            this.isActive = true;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updateDateTime = LocalDateTime.now();
    }
}