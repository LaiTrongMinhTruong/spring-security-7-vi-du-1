package vn.iotstar.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity anh xa bang {@code roles} luu tru vai tro nguoi dung trong he thong (vi du: ADMIN, USER).
 *
 * <p>Su dung {@code @Getter/@Setter} thay vi {@code @Data} va loai tru {@code users} khoi
 * {@code toString/equals/hashCode} de tranh loi {@link StackOverflowError} do quan he hai chieu
 * voi {@link User}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "users")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /**
     * Ten vai tro duy nhat (vi du: {@code ADMIN}, {@code USER}).
     * Khi nap vao Spring Security qua {@code User.withUsername(...).roles(name)},
     * Spring tu dong gan tien to {@code ROLE_} de tao quyen {@code ROLE_ADMIN}, {@code ROLE_USER}.
     */
    @Column(nullable = false, unique = true, length = 30)
    private String name;

    @Builder.Default
    @OneToMany(mappedBy = "role")
    private List<User> users = new ArrayList<>();

    public Role(String name) {
        this.name = name;
    }
}
