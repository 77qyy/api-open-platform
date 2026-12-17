package com.openplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.openplatform.common.ErrorCode;
import com.openplatform.common.service.InnerInterfaceInfoService;
import com.openplatform.exception.ThrowUtils;
import com.openplatform.mapper.InterfaceInfoMapper;
import com.openplatform.model.dto.interfaces.InterfaceInfoAddRequest;
import com.openplatform.model.dto.interfaces.InterfaceInfoUpdateRequest;
import com.openplatform.model.entity.InterfaceInfo;
import com.openplatform.model.enums.InterfaceStatusEnum;
import com.openplatform.model.vo.interfaces.InterfaceInfoVO;
import com.openplatform.service.InterfaceInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;

@DubboService(interfaceClass = InnerInterfaceInfoService.class)
@Slf4j
public class InterfaceInfoServiceImpl extends ServiceImpl<InterfaceInfoMapper, InterfaceInfo>
        implements InterfaceInfoService, InnerInterfaceInfoService {

    @Override
    public List<InterfaceInfoVO> listOnline() {
        QueryWrapper<InterfaceInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("status", InterfaceStatusEnum.ONLINE.getValue())
                .orderByAsc("id");
        return toVOList(this.list(wrapper));
    }

    @Override
    public List<InterfaceInfoVO> listAll() {
        QueryWrapper<InterfaceInfo> wrapper = new QueryWrapper<>();
        wrapper.orderByAsc("id");
        return toVOList(this.list(wrapper));
    }

    @Override
    public InterfaceInfoVO getOnlineDoc(Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);
        InterfaceInfo info = this.getById(id);
        if (info == null || info.getStatus() == null
                || info.getStatus() != InterfaceStatusEnum.ONLINE.getValue()) {
            return null;
        }
        return toVO(info);
    }

    @Override
    public InterfaceInfoVO getByIdForAdmin(Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);
        InterfaceInfo info = this.getById(id);
        return info == null ? null : toVO(info);
    }

    @Override
    public Long add(InterfaceInfoAddRequest request) {
        ThrowUtils.throwIf(request == null, ErrorCode.PARAMS_ERROR);
        String url = normalizeUrl(request.getUrl());
        String method = normalizeMethod(request.getMethod());
        assertUrlMethodUnique(url, method, null);

        InterfaceInfo info = new InterfaceInfo();
        BeanUtils.copyProperties(request, info);
        info.setUrl(url);
        info.setMethod(method);
        info.setStatus(InterfaceStatusEnum.OFFLINE.getValue());
        boolean saved = this.save(info);
        ThrowUtils.throwIf(!saved, ErrorCode.OPERATION_ERROR, "创建接口失败");
        return info.getId();
    }

    @Override
    public boolean updateInfo(InterfaceInfoUpdateRequest request) {
        ThrowUtils.throwIf(request == null || request.getId() == null, ErrorCode.PARAMS_ERROR);
        InterfaceInfo old = this.getById(request.getId());
        ThrowUtils.throwIf(old == null, ErrorCode.NOT_FOUND_ERROR, "接口不存在");

        String url = normalizeUrl(request.getUrl());
        String method = normalizeMethod(request.getMethod());
        assertUrlMethodUnique(url, method, request.getId());

        UpdateWrapper<InterfaceInfo> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", request.getId())
                .set("name", request.getName())
                .set("description", request.getDescription())
                .set("url", url)
                .set("method", method)
                .set("requestParams", request.getRequestParams())
                .set("responseParams", request.getResponseParams())
                .set("requestExample", request.getRequestExample())
                .set("responseExample", request.getResponseExample());
        return this.update(wrapper);
    }

    @Override
    public boolean online(Long id) {
        return updateStatus(id, InterfaceStatusEnum.ONLINE.getValue());
    }

    @Override
    public boolean offline(Long id) {
        return updateStatus(id, InterfaceStatusEnum.OFFLINE.getValue());
    }

    @Override
    public boolean delete(Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);
        InterfaceInfo old = this.getById(id);
        ThrowUtils.throwIf(old == null, ErrorCode.NOT_FOUND_ERROR, "接口不存在");
        return this.removeById(id);
    }

    @Override
    public boolean isOnline(String url, String method) {
        if (StringUtils.isAnyBlank(url, method)) {
            return false;
        }
        QueryWrapper<InterfaceInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("url", normalizeUrl(url))
                .eq("method", normalizeMethod(method))
                .eq("status", InterfaceStatusEnum.ONLINE.getValue())
                .last("LIMIT 1");
        return this.count(wrapper) > 0;
    }

    private boolean updateStatus(Long id, int status) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);
        InterfaceInfo old = this.getById(id);
        ThrowUtils.throwIf(old == null, ErrorCode.NOT_FOUND_ERROR, "接口不存在");
        UpdateWrapper<InterfaceInfo> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", id).set("status", status);
        return this.update(wrapper);
    }

    private void assertUrlMethodUnique(String url, String method, Long excludeId) {
        QueryWrapper<InterfaceInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("url", url).eq("method", method);
        if (excludeId != null) {
            wrapper.ne("id", excludeId);
        }
        long count = this.count(wrapper);
        ThrowUtils.throwIf(count > 0, ErrorCode.OPERATION_ERROR, "相同 url + method 的接口已存在");
    }

    private static String normalizeUrl(String url) {
        ThrowUtils.throwIf(StringUtils.isBlank(url), ErrorCode.PARAMS_ERROR, "接口路径不能为空");
        String trimmed = url.trim();
        if (!trimmed.startsWith("/")) {
            trimmed = "/" + trimmed;
        }
        if (trimmed.length() > 1 && trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private static String normalizeMethod(String method) {
        ThrowUtils.throwIf(StringUtils.isBlank(method), ErrorCode.PARAMS_ERROR, "请求方法不能为空");
        return method.trim().toUpperCase();
    }

    private List<InterfaceInfoVO> toVOList(List<InterfaceInfo> list) {
        List<InterfaceInfoVO> result = new ArrayList<InterfaceInfoVO>();
        if (list == null || list.isEmpty()) {
            return result;
        }
        for (InterfaceInfo info : list) {
            result.add(toVO(info));
        }
        return result;
    }

    private InterfaceInfoVO toVO(InterfaceInfo info) {
        InterfaceInfoVO vo = new InterfaceInfoVO();
        BeanUtils.copyProperties(info, vo);
        return vo;
    }
}
