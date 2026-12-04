package com.example.b1s8.aspect;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class SecurityAspect {

    @Before("""
            execution(* com.example.b1s8.service.ProductService.deleteProduct(..))
            && args(id, username, role)
            """)
    public void checkAdminRole(
            Long id,
            String username,
            String role
    ) {

        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new SecurityException(
                    "User " + username + " không có quyền xóa sản phẩm"
            );
        }
    }
}
