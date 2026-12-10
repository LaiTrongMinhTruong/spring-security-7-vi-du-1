package vn.iotstar.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * Entity anh xa bang {@code users} phuc vu dang nhap bang Email trong Vi du 1.
 *
 * <p>Quan he {@code ManyToOne} voi {@link Role} duoc cau hinh {@code FetchType.LAZY} de toi uu
 * truy van, va duoc tai kem bang {@code JOIN FETCH} khi xac thuc dang nhap.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"password", "role"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /** Dia chi email duy nhat, dong vai tro la ten dang nhap (principal) trong Vi du 1. */
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    /** Mat khau da duoc bam (hash) bang BCrypt, khong bao gio luu dang plain-text. */
    @Column(nullable = false, length = 150)
    private String password;

    /** Ho va ten day du (ho tro Unicode tieng Viet qua nvarchar tren SQL Server). */
    @Column(nullable = false, length = 120, columnDefinition = "nvarchar(120)")
    private String fullName;

    /** Trang thai kich hoat tai khoan; tai khoan {@code false} se bi Spring Security tu choi dang nhap. */
    @Builder.Default
    @Column(nullable = false)
    private boolean enabled = false;

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @PrePersist
    void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.email != null) {
            this.email = this.email.trim().toLowerCase();
        }
    }
}
