package vn.iotstar.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO bieu dien du lieu form dang nhap bang email va mat khau.
 *
 * <p>Luu y: Luong POST {@code /login} do Spring Security {@code UsernamePasswordAuthenticationFilter}
 * truc tiep xu ly voi tham so {@code email} va {@code password}; DTO nay dung de rang buoc
 * cau truc va validate du lieu dau vao khi can.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginDTO {

    @Email(message = "Email khong hop le")
    @NotBlank(message = "Email khong duoc de trong")
    private String email;

    @NotBlank(message = "Mat khau khong duoc de trong")
    @Size(min = 6, max = 100, message = "Mat khau phai tu 6 den 100 ky tu")
    private String password;
}
