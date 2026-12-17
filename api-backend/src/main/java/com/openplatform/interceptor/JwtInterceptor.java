package com.openplatform.interceptor;

import com.openplatform.common.ErrorCode;
import com.openplatform.constant.UserConstant;
import com.openplatform.exception.BusinessException;
import com.openplatform.model.entity.User;
import com.openplatform.model.enums.UserRoleEnum;
import com.openplatform.service.UserService;
import com.openplatform.utils.JwtUtils;
import io.jsonwebtoken.JwtException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT 登录拦截器
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtils jwtUtils;

    @Resource
    private UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = extractToken(request);
        if (StringUtils.isBlank(token)) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        try {
            Long userId = jwtUtils.getUserId(token);
            User user = userService.getById(userId);
            if (user == null) {
                throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR, "用户不存在");
            }
            if (UserRoleEnum.BAN.getValue().equals(user.getUserRole())) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "账号已被封禁");
            }
            request.setAttribute(UserConstant.USER_LOGIN_STATE, user);
            return true;
        } catch (JwtException e) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR, "登录已过期，请重新登录");
        }
    }

    private String extractToken(HttpServletRequest request) {
        String authorization = request.getHeader(UserConstant.AUTHORIZATION_HEADER);
        if (StringUtils.isBlank(authorization) || !authorization.startsWith(UserConstant.TOKEN_PREFIX)) {
            return null;
        }
        return authorization.substring(UserConstant.TOKEN_PREFIX.length()).trim();
    }
}
