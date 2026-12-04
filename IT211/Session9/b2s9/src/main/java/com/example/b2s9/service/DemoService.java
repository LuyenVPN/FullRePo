package com.example.b2s9.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DemoService {

    private static final Logger logger =
            LoggerFactory.getLogger(DemoService.class);

    public String applyDiscount(String userId, String code) {

        if (code.equals("VIP")) {

            logger.info(
                    "Áp dụng thành công cho user: {}",
                    userId
            );

            return "Áp dụng mã thành công";

        } else if (code.equals("EXPIRED")) {

            logger.warn(
                    "Mã giảm giá đã hết hạn: {}",
                    code
            );

            return "Mã giảm giá đã hết hạn";

        } else {

            logger.error(
                    "Lỗi mất kết nối DB khi check mã: {}",
                    code
            );

            return "Lỗi hệ thống";

        }
    }
}