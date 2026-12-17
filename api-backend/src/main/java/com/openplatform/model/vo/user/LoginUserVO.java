package com.openplatform.model.vo.user;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 登录用户视图（脱敏）
 */
@Data
public class LoginUserVO implements Serializable {

    private Long id;

    private String userAccount;

    private String userName;

    private String userAvatar;

    private String userProfile;

    private String userRole;

    private Date createTime;

    private Date updateTime;

    /**
     * JWT 令牌，仅登录/注册时返回
     */
    private String token;

    private static final long serialVersionUID = 1L;
}
