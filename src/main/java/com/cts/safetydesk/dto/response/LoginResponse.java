package com.cts.safetydesk.dto.response;

import com.cts.safetydesk.enums.Role;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {

    private String accessToken;
    private String refreshToken;
    private Long userId;
    private Role role;
    private Long siteId;
}
