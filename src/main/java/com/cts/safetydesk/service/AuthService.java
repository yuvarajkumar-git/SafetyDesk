package com.cts.safetydesk.service;

import com.cts.safetydesk.dto.request.LoginRequest;
import com.cts.safetydesk.dto.request.RefreshRequest;
import com.cts.safetydesk.dto.response.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    LoginResponse refresh(RefreshRequest request);
}