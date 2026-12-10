package vn.iotstar.mapper;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit test xac minh MapStruct {@link UserMapper} anh xa chinh xac hai chieu Entity &lt;-&gt; DTO.
 */
class UserMapperTest {

    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);

    @Test
    void toDto_mapsRoleFieldsAndUserAttributes() {
        Role adminRole = Role.builder().id(1L).name("ADMIN").build();
        LocalDateTime now = LocalDateTime.of(2026, 12, 10, 14, 0);
        User entity = User.builder()
                .id(10L)
                .email("trungnh@hcmute.edu.vn")
                .password("encoded-secret")
                .fullName("System Administrator")
                .enabled(true)
                .createdAt(now)
                .role(adminRole)
                .build();

        UserDTO dto = userMapper.toDto(entity);

        assertThat(dto.getId()).isEqualTo(10L);
        assertThat(dto.getEmail()).isEqualTo("trungnh@hcmute.edu.vn");
        assertThat(dto.getFullName()).isEqualTo("System Administrator");
        assertThat(dto.getRoleId()).isEqualTo(1L);
        assertThat(dto.getRoleName()).isEqualTo("ADMIN");
        assertThat(dto.isEnabled()).isTrue();
        assertThat(dto.getCreatedAt()).isEqualTo(now);
    }

    @Test
    void toEntity_ignoresRoleAndPasswordForSafety() {
        UserDTO dto = UserDTO.builder()
                .id(20L)
                .email("user@iotstar.vn")
                .fullName("Nguyen Van An")
                .roleId(2L)
                .roleName("USER")
                .enabled(true)
                .build();

        User entity = userMapper.toEntity(dto);

        assertThat(entity.getId()).isEqualTo(20L);
        assertThat(entity.getEmail()).isEqualTo("user@iotstar.vn");
        assertThat(entity.getFullName()).isEqualTo("Nguyen Van An");
        assertThat(entity.getRole()).isNull();
        assertThat(entity.getPassword()).isNull();
    }
}
