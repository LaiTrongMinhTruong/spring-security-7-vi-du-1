package vn.iotstar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Diem khoi chay ung dung Spring Boot 4.1.1 cho Vi du 1.
 *
 * <p>Pham vi chuc nang:
 * <ul>
 *     <li>Xac thuc dang nhap bang Email voi Spring Security 7</li>
 *     <li>Quan ly bang {@code roles} va {@code users} qua Spring Data JPA</li>
 *     <li>Chuyen doi Entity &lt;-&gt; DTO bang MapStruct</li>
 *     <li>Giao dien Thymeleaf su dung fragment thuan ({@code th:replace}), KHONG dung Layout Dialect</li>
 * </ul>
 */
@SpringBootApplication
public class Springboot18Application {

    public static void main(String[] args) {
        SpringApplication.run(Springboot18Application.class, args);
    }
}
