package com.example.b3s19.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LogoutRequest {

    private Long userId;

    private String deviceId;
}
