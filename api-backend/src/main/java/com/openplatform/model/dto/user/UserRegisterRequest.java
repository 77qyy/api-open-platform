package com.openplatform.model.dto.user;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 用户注册请求
 */
@Data
public class UserRegisterRequest implements Serializable {

    @NotBlank(message = "账号不能为空")
    @Size(min = 4, max = 256, message = "账号长度需在 4-256 之间")
    private String userAccount;

    @NotBlank(message = "密码不能为空")
    @Size(min = 8, max = 512, message = "密码长度需在 8-512 之间")
    private String userPassword;

    @NotBlank(message = "确认密码不能为空")
    @Size(min = 8, max = 512, message = "确认密码长度需在 8-512 之间")
    private String checkPassword;

    private static final long serialVersionUID = 1L;
}
