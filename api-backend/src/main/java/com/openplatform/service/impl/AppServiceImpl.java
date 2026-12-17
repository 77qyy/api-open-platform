package com.openplatform.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.openplatform.common.ErrorCode;
import com.openplatform.common.model.vo.AppAuthVO;
import com.openplatform.common.service.InnerAppService;
import com.openplatform.exception.ThrowUtils;
import com.openplatform.mapper.AppMapper;
import com.openplatform.model.dto.app.AppAddRequest;
import com.openplatform.model.dto.app.AppUpdateRequest;
import com.openplatform.model.entity.App;
import com.openplatform.model.vo.app.AppCreateVO;
import com.openplatform.model.vo.app.AppVO;
import com.openplatform.service.AppService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;

@DubboService(interfaceClass = InnerAppService.class)
@Slf4j
public class AppServiceImpl extends ServiceImpl<AppMapper, App> implements AppService, InnerAppService {

    @Override
    public AppCreateVO add(AppAddRequest appAddRequest, Long userId) {
        App app = new App();
        app.setAppDesc(appAddRequest.getAppDesc());
        app.setAccessKey("ak_" + RandomUtil.randomString(16));
        app.setSecretKey("sk_" + RandomUtil.randomString(32));
        app.setUserId(userId);
        app.setStatus(1); // 正常

        boolean saved = this.save(app);
        ThrowUtils.throwIf(!saved, ErrorCode.OPERATION_ERROR, "创建失败");

        return getAppCreateVO(app);

    }

    @Override
    public List<AppVO> list(Long userId) {
        QueryWrapper<App> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userId", userId)
                .orderByDesc("createTime");
        List<App> appList = this.baseMapper.selectList(queryWrapper);

        return getAppVO(appList);
    }

    @Override
    public AppAuthVO getSecretKeyByAccessKey(String accessKey) {
        QueryWrapper<App> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("accessKey", accessKey);
        App app = this.getOne(queryWrapper);

        return getAppAuthVO(app);
    }

    @Override
    public Integer update(AppUpdateRequest appUpdateRequest) {
        UpdateWrapper<App> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", appUpdateRequest.getId())
                .eq("userId", appUpdateRequest.getUserId())
                .set("appDesc", appUpdateRequest.getAppDesc());

        return this.baseMapper.update(updateWrapper);
    }

    @Override
    public Boolean delete(Long id, Long userId) {
        QueryWrapper<App> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", id)
                .eq("userId", userId);

        return this.remove(queryWrapper);
    }

    @Override
    public AppCreateVO reset(Long id, Long userId) {
        // 1. 查出并校验归属（或 update 条件带 userId，影响行数判断）
        App app = this.getOne(new QueryWrapper<App>()
                .eq("id", id)
                .eq("userId", userId));
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR, "应用不存在或无权操作");

        // 2. 生成新密钥
        String newSecretKey = "sk_" + RandomUtil.randomString(32);

        // 3. 更新库
        app.setSecretKey(newSecretKey);
        boolean updated = this.updateById(app);
        ThrowUtils.throwIf(!updated, ErrorCode.OPERATION_ERROR, "重置失败");

        return getAppCreateVO(app);
    }

    @Override
    public Boolean online(Long id, Long userId) {
        UpdateWrapper<App> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .eq("userId", userId)
                .set("status", 1);

        return this.update(updateWrapper);
    }

    @Override
    public Boolean offline(Long id, Long userId) {
        UpdateWrapper<App> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .eq("userId", userId)
                .set("status", 2);

        return this.update(updateWrapper);
    }

    private AppCreateVO getAppCreateVO(App app) {
        if(app == null) {
            return null;
        }

        AppCreateVO appCreateVO = new AppCreateVO();
        BeanUtils.copyProperties(app, appCreateVO);

        return appCreateVO;
    }

    private List<AppVO> getAppVO(List<App> appList) {
        if(appList == null || appList.isEmpty()) {
            return new ArrayList<>();
        }

        List<AppVO> appVOList = new ArrayList<>();
        for(App app : appList) {
            AppVO appVO = new AppVO();
            BeanUtils.copyProperties(app, appVO);
            appVOList.add(appVO);
        }

        return appVOList;
    }

    private AppAuthVO getAppAuthVO(App app) {
        if(app == null) {
            return null;
        }

        AppAuthVO appAuthVO = new AppAuthVO();
        BeanUtils.copyProperties(app, appAuthVO);

        return appAuthVO;
    }
}
