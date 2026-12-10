package vn.iotstar.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.iotstar.entity.Role;

import java.util.Optional;

/**
 * Repository thao tac voi bang {@code roles}.
 */
public interface RoleRepository extends JpaRepository<Role, Long> {

    /** Tim vai tro theo ten khong phan biet hoa/thuong (vi du: {@code ADMIN}, {@code USER}). */
    Optional<Role> findByNameIgnoreCase(String name);
}
