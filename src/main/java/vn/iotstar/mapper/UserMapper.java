package vn.iotstar.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.User;

/**
 * MapStruct Mapper chuyen doi hai chieu giua {@link User} (JPA Entity) va {@link UserDTO}.
 *
 * <p>MapStruct sinh code implementation tai compile-time (khong dung reflection),
 * duoc dang ky la Spring Bean nho {@code componentModel = "spring"}.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    /**
     * Chuyen {@link User} sang {@link UserDTO}, lam phang thong tin {@code role.id} va {@code role.name}.
     */
    @Mapping(target = "roleId", source = "role.id")
    @Mapping(target = "roleName", source = "role.name")
    UserDTO toDto(User entity);

    /**
     * Chuyen {@link UserDTO} sang {@link User}.
     * Bo qua {@code role} va {@code password} de tang Service tu gan an toan.
     */
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "password", ignore = true)
    User toEntity(UserDTO dto);
}
