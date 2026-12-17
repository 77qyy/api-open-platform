package com.openplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.openplatform.common.ErrorCode;
import com.openplatform.constant.UserConstant;
import com.openplatform.exception.BusinessException;
import com.openplatform.exception.ThrowUtils;
import com.openplatform.mapper.UserMapper;
import com.openplatform.model.dto.user.UserLoginRequest;
import com.openplatform.model.dto.user.UserRegisterRequest;
import com.openplatform.model.entity.User;
import com.openplatform.model.enums.UserRoleEnum;
import com.openplatform.model.vo.user.LoginUserVO;
import com.openplatform.service.UserQuotaService;
import com.openplatform.service.UserService;
import com.openplatform.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 用户服务实现
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private JwtUtils jwtUtils;

    @Resource
    private UserQuotaService userQuotaService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public long userRegister(UserRegisterRequest userRegisterRequest) {
        String userAccount = userRegisterRequest.getUserAccount();
        String userPassword = userRegisterRequest.getUserPassword();
        String checkPassword = userRegisterRequest.getCheckPassword();
        ThrowUtils.throwIf(!userPassword.equals(checkPassword), ErrorCode.PARAMS_ERROR, "两次输入的密码不一致");

        synchronized (userAccount.intern()) {
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("userAccount", userAccount);
            long count = this.baseMapper.selectCount(queryWrapper);
            ThrowUtils.throwIf(count > 0, ErrorCode.PARAMS_ERROR, "账号已存在");

            User user = new User();
            user.setUserAccount(userAccount);
            user.setUserPassword(passwordEncoder.encode(userPassword));
            user.setUserName("用户" + userAccount);
            user.setUserRole(UserRoleEnum.USER.getValue());
            boolean saved = this.save(user);
            ThrowUtils.throwIf(!saved, ErrorCode.OPERATION_ERROR, "注册失败");
            // 注册成功赠送全接口共用调用次数
            userQuotaService.initForUser(user.getId());
            return user.getId();
        }
    }

    @Override
    public LoginUserVO userLogin(UserLoginRequest userLoginRequest) {
        String userAccount = userLoginRequest.getUserAccount();
        String userPassword = userLoginRequest.getUserPassword();

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount", userAccount);
        User user = this.baseMapper.selectOne(queryWrapper);
        if (user == null || !passwordEncoder.matches(userPassword, user.getUserPassword())) {
            log.info("user login failed, account={}", userAccount);
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号或密码错误");
        }
        if (UserRoleEnum.BAN.getValue().equals(user.getUserRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "账号已被封禁");
        }

        LoginUserVO loginUserVO = getLoginUserVO(user);
        loginUserVO.setToken(jwtUtils.generateToken(user.getId(), user.getUserRole()));
        return loginUserVO;
    }

    @Override
    public User getLoginUser(HttpServletRequest request) {
        Object userObj = request.getAttribute(UserConstant.USER_LOGIN_STATE);
        if (userObj == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        return (User) userObj;
    }

    @Override
    public LoginUserVO getLoginUserVO(User user) {
        if (user == null) {
            return null;
        }
        LoginUserVO loginUserVO = new LoginUserVO();
        BeanUtils.copyProperties(user, loginUserVO);
        return loginUserVO;
    }

    @Override
    public boolean isAdmin(User user) {
        return user != null && UserRoleEnum.ADMIN.getValue().equals(user.getUserRole());
    }
}
