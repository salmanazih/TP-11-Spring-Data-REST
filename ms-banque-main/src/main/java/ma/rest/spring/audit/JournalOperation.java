package ma.rest.spring.audit;

import java.time.Instant;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "journal_operation")
@Getter
@Setter
@NoArgsConstructor
public class JournalOperation {

    public enum Operation {
        CREATION,
        MODIFICATION,
        SUPPRESSION
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Operation operation;

    @Column(name = "entite", nullable = false, length = 32)
    private String entite;

    @Column(name = "entite_id")
    private Long entiteId;

    @Column(name = "resume", length = 255)
    private String resume;

    @Column(name = "horodatage", nullable = false)
    private Instant horodatage;

    public JournalOperation(Operation operation, String entite, Long entiteId, String resume) {
        this.operation = operation;
        this.entite = entite;
        this.entiteId = entiteId;
        this.resume = resume;
        this.horodatage = Instant.now();
    }
}
