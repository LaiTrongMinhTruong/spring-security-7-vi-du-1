package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.UserService;

import java.util.List;
import java.util.Optional;

/**
 * Trien khai {@link UserService}, su dung {@link UserMapper} (MapStruct) de anh xa
 * tu JPA Entity sang DTO truoc khi tra ve Controller/Thymeleaf.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public Optional<UserDTO> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return userRepository.findByEmailWithRole(email.trim())
                .map(userMapper::toDto);
    }

    @Override
    public List<UserDTO> findAllUsers() {
        return userRepository.findAllWithRole().stream()
                .map(userMapper::toDto)
                .toList();
    }

    @Override
    public long countTotalUsers() {
        return userRepository.count();
    }

    @Override
    public long countActiveUsers() {
        return userRepository.countByEnabledTrue();
    }

    @Override
    public long countUsersByRole(String roleName) {
        return userRepository.countByRoleNameIgnoreCase(roleName);
    }
}
