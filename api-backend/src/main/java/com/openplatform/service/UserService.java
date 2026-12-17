package com.openplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.openplatform.model.dto.user.UserLoginRequest;
import com.openplatform.model.dto.user.UserRegisterRequest;
import com.openplatform.model.entity.User;
import com.openplatform.model.vo.user.LoginUserVO;

import javax.servlet.http.HttpServletRequest;

/**
 * 用户服务
 */
public interface UserService extends IService<User> {

    long userRegister(UserRegisterRequest userRegisterRequest);

    LoginUserVO userLogin(UserLoginRequest userLoginRequest);

    User getLoginUser(HttpServletRequest request);

    LoginUserVO getLoginUserVO(User user);



    boolean isAdmin(User user);
}
