package vn.iotstar.service;

import vn.iotstar.dto.UserDTO;

import java.util.List;
import java.util.Optional;

/**
 * Tang nghiep vu doc va thong ke nguoi dung cho giao dien Home, Profile va Admin Dashboard.
 */
public interface UserService {

    /** Tim nguoi dung theo email (kem role) va chuyen sang {@link UserDTO} bang MapStruct. */
    Optional<UserDTO> findByEmail(String email);

    /** Lay danh sach toan bo nguoi dung dang {@link UserDTO} cho Admin Dashboard. */
    List<UserDTO> findAllUsers();

    long countTotalUsers();

    long countActiveUsers();

    long countUsersByRole(String roleName);
}
