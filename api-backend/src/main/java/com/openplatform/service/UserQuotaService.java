package com.openplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.openplatform.model.entity.UserQuota;
import com.openplatform.model.vo.quota.UserQuotaVO;

public interface UserQuotaService extends IService<UserQuota> {

    /**
     * 为新用户初始化额度
     */
    void initForUser(Long userId);

    /**
     * 查询用户额度
     */
    UserQuotaVO getByUserId(Long userId);
}
