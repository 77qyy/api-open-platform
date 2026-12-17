package com.openplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.openplatform.common.ErrorCode;
import com.openplatform.common.service.InnerUserQuotaService;
import com.openplatform.constant.QuotaConstant;
import com.openplatform.exception.ThrowUtils;
import com.openplatform.mapper.UserQuotaMapper;
import com.openplatform.model.entity.UserQuota;
import com.openplatform.model.vo.quota.UserQuotaVO;
import com.openplatform.service.UserQuotaService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;

@DubboService(interfaceClass = InnerUserQuotaService.class)
@Slf4j
public class UserQuotaServiceImpl extends ServiceImpl<UserQuotaMapper, UserQuota>
        implements UserQuotaService, InnerUserQuotaService {

    @Override
    public void initForUser(Long userId) {
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR);
        long exists = this.count(new QueryWrapper<UserQuota>().eq("userId", userId));
        if (exists > 0) {
            return;
        }
        UserQuota quota = new UserQuota();
        quota.setUserId(userId);
        quota.setTotalNum(QuotaConstant.DEFAULT_TOTAL_NUM);
        quota.setLeftNum(QuotaConstant.DEFAULT_LEFT_NUM);
        boolean saved = this.save(quota);
        ThrowUtils.throwIf(!saved, ErrorCode.OPERATION_ERROR, "初始化调用额度失败");
    }

    @Override
    public UserQuotaVO getByUserId(Long userId) {
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR);
        UserQuota quota = this.getOne(new QueryWrapper<UserQuota>().eq("userId", userId));
        ThrowUtils.throwIf(quota == null, ErrorCode.NOT_FOUND_ERROR, "调用额度不存在");
        UserQuotaVO vo = new UserQuotaVO();
        vo.setUserId(quota.getUserId());
        vo.setTotalNum(quota.getTotalNum());
        vo.setLeftNum(quota.getLeftNum());
        return vo;
    }

    @Override
    public boolean hasRemaining(Long userId) {
        if (userId == null || userId <= 0) {
            return false;
        }
        UserQuota quota = this.getOne(new QueryWrapper<UserQuota>().eq("userId", userId));
        return quota != null && quota.getLeftNum() != null && quota.getLeftNum() > 0;
    }

    @Override
    public boolean deductOne(Long userId) {
        if (userId == null || userId <= 0) {
            return false;
        }
        return this.baseMapper.deductOne(userId) > 0;
    }
}
