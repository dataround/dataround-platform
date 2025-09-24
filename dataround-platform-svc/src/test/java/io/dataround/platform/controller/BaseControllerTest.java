/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.dataround.platform.common.CookieUtils;
import io.dataround.platform.common.JwtUtil;
import jakarta.servlet.http.Cookie;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

/**
 * Controller for BaseControllerTest
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@AutoConfigureMockMvc

public class BaseControllerTest {

    // testuser's id
    protected Long userId = 2L;

    public Cookie genCookie(Long userId) {
        String token = JwtUtil.genToken(null);
        return CookieUtils.addUidCookie( token, null, null);
    }

    public static String asJsonString(final Object obj) {
        try {
            return new ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
