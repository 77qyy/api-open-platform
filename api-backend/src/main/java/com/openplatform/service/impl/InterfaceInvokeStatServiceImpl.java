package com.openplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.openplatform.mapper.InterfaceInvokeStatMapper;
import com.openplatform.model.entity.InterfaceInvokeStat;
import com.openplatform.model.vo.stat.InterfaceInvokeStatVO;
import com.openplatform.service.InterfaceInvokeStatService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class InterfaceInvokeStatServiceImpl
        extends ServiceImpl<InterfaceInvokeStatMapper, InterfaceInvokeStat>
        implements InterfaceInvokeStatService {

    @Override
    public void addCount(String url, String method, Date statDate,
                         long successDelta, long failDelta) {
        if (url == null || method == null || statDate == null) {
            return;
        }
        if (successDelta == 0 && failDelta == 0) {
            return;
        }
        this.baseMapper.upsertAdd(url, method.toUpperCase(), statDate, successDelta, failDelta);
    }

    @Override
    public List<InterfaceInvokeStatVO> listRecentDays(int days) {
        int safeDays = days <= 0 ? 7 : days;
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.DATE, -(safeDays - 1));
        Date from = cal.getTime();

        List<InterfaceInvokeStat> list = this.list(new QueryWrapper<InterfaceInvokeStat>()
                .ge("statDate", from)
                .orderByAsc("statDate")
                .orderByAsc("interfaceUrl"));

        List<InterfaceInvokeStatVO> result = new ArrayList<InterfaceInvokeStatVO>();
        for (InterfaceInvokeStat item : list) {
            InterfaceInvokeStatVO vo = new InterfaceInvokeStatVO();
            BeanUtils.copyProperties(item, vo);
            result.add(vo);
        }
        return result;
    }
}