package com.openplatform.service;

import com.openplatform.model.vo.stat.InterfaceInvokeStatVO;

import java.util.Date;
import java.util.List;

public interface InterfaceInvokeStatService {

    void addCount(String url, String method, Date statDate, long successDelta, long failDelta);

    /** 查询近 N 天汇总 */
    List<InterfaceInvokeStatVO> listRecentDays(int days);
}