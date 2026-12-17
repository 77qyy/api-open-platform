package com.openplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.openplatform.model.dto.interfaces.InterfaceInfoAddRequest;
import com.openplatform.model.dto.interfaces.InterfaceInfoUpdateRequest;
import com.openplatform.model.entity.InterfaceInfo;
import com.openplatform.model.vo.interfaces.InterfaceInfoVO;

import java.util.List;

public interface InterfaceInfoService extends IService<InterfaceInfo> {

    /**
     * 用户：已上线接口列表
     */
    List<InterfaceInfoVO> listOnline();

    /**
     * 管理员：全部接口列表
     */
    List<InterfaceInfoVO> listAll();

    /**
     * 用户：查看已上线接口文档；未上线或不存在返回 null
     */
    InterfaceInfoVO getOnlineDoc(Long id);

    /**
     * 管理员：查看任意接口详情
     */
    InterfaceInfoVO getByIdForAdmin(Long id);

    Long add(InterfaceInfoAddRequest request);

    boolean updateInfo(InterfaceInfoUpdateRequest request);

    boolean online(Long id);

    boolean offline(Long id);

    /**
     * 管理员：逻辑删除接口
     */
    boolean delete(Long id);
}
