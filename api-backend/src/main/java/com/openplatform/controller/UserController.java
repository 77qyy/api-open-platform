package com.openplatform.controller;

import com.openplatform.common.BaseResponse;
import com.openplatform.common.ResultUtils;
import com.openplatform.model.dto.user.UserLoginRequest;
import com.openplatform.model.dto.user.UserRegisterRequest;
import com.openplatform.model.entity.User;
import com.openplatform.model.vo.quota.UserQuotaVO;
import com.openplatform.model.vo.user.LoginUserVO;
import com.openplatform.service.UserQuotaService;
import com.openplatform.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 用户接口
 */
@RestController
@RequestMapping("/user")
@Slf4j
@Api(tags = "用户模块")
public class UserController {

    @Resource
    private UserService userService;

    @Resource
    private UserQuotaService userQuotaService;

    @PostMapping("/register")
    @ApiOperation("用户注册")
    public BaseResponse<Long> userRegister(@Valid @RequestBody UserRegisterRequest userRegisterRequest) {
        long userId = userService.userRegister(userRegisterRequest);
        return ResultUtils.success(userId);
    }

    @PostMapping("/login")
    @ApiOperation("用户登录")
    public BaseResponse<LoginUserVO> userLogin(@Valid @RequestBody UserLoginRequest userLoginRequest) {
        LoginUserVO loginUserVO = userService.userLogin(userLoginRequest);
        return ResultUtils.success(loginUserVO);
    }

    @GetMapping("/get/login")
    @ApiOperation("获取当前登录用户")
    public BaseResponse<LoginUserVO> getLoginUser(HttpServletRequest request) {
        User user = userService.getLoginUser(request);
        LoginUserVO loginUserVO = userService.getLoginUserVO(user);
        return ResultUtils.success(loginUserVO);
    }

    @GetMapping("/quota")
    @ApiOperation("查询当前用户调用额度（全接口共用）")
    public BaseResponse<UserQuotaVO> getQuota(HttpServletRequest request) {
        User user = userService.getLoginUser(request);
        return ResultUtils.success(userQuotaService.getByUserId(user.getId()));
    }
}
