package vn.iotstar.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO truyen tai thong tin nguoi dung ra tang Controller/View ma khong de lo {@code password}
 * hay lazy proxy cua JPA Entity.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {

    private Long id;

    @Email(message = "Email khong dung dinh dang")
    @NotBlank(message = "Email khong duoc de trong")
    private String email;

    @NotBlank(message = "Ho va ten khong duoc de trong")
    private String fullName;

    @NotNull(message = "Vai tro khong duoc de trong")
    private Long roleId;

    private String roleName;

    private boolean enabled;

    private LocalDateTime createdAt;
}
