package com.openplatform.service;

import com.openplatform.common.model.vo.AppAuthVO;
import com.openplatform.model.dto.app.AppAddRequest;
import com.openplatform.model.dto.app.AppUpdateRequest;
import com.openplatform.model.vo.app.AppCreateVO;
import com.openplatform.model.vo.app.AppVO;

import java.util.List;

public interface AppService {
    AppCreateVO add(AppAddRequest appAddRequest, Long userId);

    List<AppVO> list(Long userId);

    AppAuthVO getSecretKeyByAccessKey(String accessKey);

    Integer update(AppUpdateRequest appUpdateRequest);

    Boolean delete(Long id, Long userId);

    AppCreateVO reset(Long id, Long userId);

    Boolean online(Long id, Long userId);

    Boolean offline(Long id, Long userId);
}
