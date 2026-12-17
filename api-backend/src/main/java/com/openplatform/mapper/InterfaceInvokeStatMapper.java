package com.openplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openplatform.model.entity.InterfaceInvokeStat;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

public interface InterfaceInvokeStatMapper extends BaseMapper<InterfaceInvokeStat> {

    @Insert("INSERT INTO interface_invoke_stat " +
            "(interfaceUrl, method, statDate, successCount, failCount) " +
            "VALUES (#{url}, #{method}, #{statDate}, #{success}, #{fail}) " +
            "ON DUPLICATE KEY UPDATE " +
            "successCount = successCount + VALUES(successCount), " +
            "failCount = failCount + VALUES(failCount)")
    int upsertAdd(@Param("url") String url,
                  @Param("method") String method,
                  @Param("statDate") Date statDate,
                  @Param("success") long success,
                  @Param("fail") long fail);
}