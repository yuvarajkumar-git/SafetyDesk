package com.cts.safetydesk.dto.response;


import com.cts.safetydesk.enums.Role;
import com.cts.safetydesk.enums.UserStatus;

import lombok.Builder;
import lombok.Data;

/**
 * Outgoing payload representing a User.
 * Notice: NO password field — it is never exposed.
 */
@Data
@Builder
public class UserResponse {

    private Long userId;
    private String name;
    private Role role;
    private String email;
    private String phone;
    private Long siteId;
    private Long departmentId;
    private UserStatus status;
}
