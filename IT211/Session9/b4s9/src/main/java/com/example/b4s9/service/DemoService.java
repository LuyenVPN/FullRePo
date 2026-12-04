package com.example.b4s9.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DemoService {

    public String testLog(String type) {

        log.debug("DEBUG - Đang debug hệ thống");

        log.info("INFO - Hệ thống hoạt động bình thường");

        log.warn("WARN - Người dùng nhập dữ liệu chưa hợp lệ");

        log.error("ERROR - Mất kết nối database");

        return "Đã ghi log thành công";
    }
}