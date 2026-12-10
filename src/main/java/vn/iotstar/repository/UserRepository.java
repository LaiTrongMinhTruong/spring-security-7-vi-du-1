package vn.iotstar.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.iotstar.entity.User;

import java.util.List;
import java.util.Optional;

/**
 * Repository thao tac voi bang {@code users}.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    Page<User> findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
            String email, String fullName, Pageable pageable);

    /**
     * Tai {@link User} kem {@link vn.iotstar.entity.Role} trong mot truy van duy nhat
     * bang {@code JOIN FETCH} de tranh {@code LazyInitializationException} khi
     * {@code spring.jpa.open-in-view=false} va ho tro khong phan biet chu hoa/thuong cua email.
     */
    @Query("""
            SELECT u
            FROM User u
            JOIN FETCH u.role
            WHERE LOWER(u.email) = LOWER(:email)
            """)
    Optional<User> findByEmailWithRole(@Param("email") String email);

    /**
     * Tai toan bo nguoi dung kem role cho trang Admin Dashboard (tranh loi N+1 query).
     */
    @Query("""
            SELECT u
            FROM User u
            JOIN FETCH u.role
            ORDER BY u.id ASC
            """)
    List<User> findAllWithRole();

    long countByRoleNameIgnoreCase(String roleName);

    long countByEnabledTrue();
}
