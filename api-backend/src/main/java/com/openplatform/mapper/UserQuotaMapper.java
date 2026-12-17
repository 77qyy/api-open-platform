package com.openplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openplatform.model.entity.UserQuota;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface UserQuotaMapper extends BaseMapper<UserQuota> {

    /**
     * 原子扣减 1 次
     *
     * @return 影响行数，1=成功，0=不足或不存在
     */
    @Update("UPDATE user_quota SET leftNum = leftNum - 1 WHERE userId = #{userId} AND leftNum > 0")
    int deductOne(@Param("userId") Long userId);
}
