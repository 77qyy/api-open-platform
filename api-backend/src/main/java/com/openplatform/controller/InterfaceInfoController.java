package com.openplatform.controller;

import com.openplatform.annotation.AuthCheck;
import com.openplatform.common.BaseResponse;
import com.openplatform.common.ErrorCode;
import com.openplatform.common.ResultUtils;
import com.openplatform.exception.ThrowUtils;
import com.openplatform.model.dto.interfaces.InterfaceInfoAddRequest;
import com.openplatform.model.dto.interfaces.InterfaceInfoUpdateRequest;
import com.openplatform.model.dto.interfaces.InterfaceInvokeRequest;
import com.openplatform.model.entity.User;
import com.openplatform.model.enums.UserRoleEnum;
import com.openplatform.model.vo.interfaces.InterfaceInfoVO;
import com.openplatform.model.vo.interfaces.InterfaceInvokeVO;
import com.openplatform.service.InterfaceInfoService;
import com.openplatform.service.InterfaceInvokeService;
import com.openplatform.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/interface")
@Slf4j
@Api(tags = "接口目录")
public class InterfaceInfoController {

    @Resource
    private InterfaceInfoService interfaceInfoService;

    @Resource
    private InterfaceInvokeService interfaceInvokeService;

    @Resource
    private UserService userService;

    // ---------- 普通用户 ----------

    @GetMapping("/list")
    @ApiOperation("已上线接口列表")
    public BaseResponse<List<InterfaceInfoVO>> listOnline() {
        return ResultUtils.success(interfaceInfoService.listOnline());
    }

    @GetMapping("/get")
    @ApiOperation("查看已上线接口文档")
    public BaseResponse<InterfaceInfoVO> getOnlineDoc(@RequestParam Long id) {
        InterfaceInfoVO vo = interfaceInfoService.getOnlineDoc(id);
        ThrowUtils.throwIf(vo == null, ErrorCode.NOT_FOUND_ERROR, "接口不存在或未上线");
        return ResultUtils.success(vo);
    }

    @PostMapping("/invoke")
    @ApiOperation("在线调试：仅传业务参数，后端签名后经网关调用")
    public BaseResponse<InterfaceInvokeVO> invoke(@Valid @RequestBody InterfaceInvokeRequest request,
                                                  javax.servlet.http.HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        return ResultUtils.success(interfaceInvokeService.invoke(request, loginUser.getId()));
    }

    // ---------- 管理员 ----------

    @GetMapping("/list/all")
    @ApiOperation("全部接口列表（管理员）")
    @AuthCheck(mustRole = UserRoleEnum.ADMIN_ROLE)
    public BaseResponse<List<InterfaceInfoVO>> listAll() {
        return ResultUtils.success(interfaceInfoService.listAll());
    }

    @GetMapping("/get/admin")
    @ApiOperation("查看接口详情含下线（管理员）")
    @AuthCheck(mustRole = UserRoleEnum.ADMIN_ROLE)
    public BaseResponse<InterfaceInfoVO> getForAdmin(@RequestParam Long id) {
        InterfaceInfoVO vo = interfaceInfoService.getByIdForAdmin(id);
        ThrowUtils.throwIf(vo == null, ErrorCode.NOT_FOUND_ERROR, "接口不存在");
        return ResultUtils.success(vo);
    }

    @PostMapping("/add")
    @ApiOperation("新增接口（管理员，默认下线）")
    @AuthCheck(mustRole = UserRoleEnum.ADMIN_ROLE)
    public BaseResponse<Long> add(@Valid @RequestBody InterfaceInfoAddRequest request) {
        return ResultUtils.success(interfaceInfoService.add(request));
    }

    @PostMapping("/update")
    @ApiOperation("修改接口信息（管理员）")
    @AuthCheck(mustRole = UserRoleEnum.ADMIN_ROLE)
    public BaseResponse<Boolean> update(@Valid @RequestBody InterfaceInfoUpdateRequest request) {
        boolean ok = interfaceInfoService.updateInfo(request);
        ThrowUtils.throwIf(!ok, ErrorCode.OPERATION_ERROR, "修改失败");
        return ResultUtils.success(true);
    }

    @PostMapping("/online")
    @ApiOperation("上线接口（管理员）")
    @AuthCheck(mustRole = UserRoleEnum.ADMIN_ROLE)
    public BaseResponse<Boolean> online(@RequestParam Long id) {
        boolean ok = interfaceInfoService.online(id);
        ThrowUtils.throwIf(!ok, ErrorCode.OPERATION_ERROR, "上线失败");
        return ResultUtils.success(true);
    }

    @PostMapping("/offline")
    @ApiOperation("下线接口（管理员）")
    @AuthCheck(mustRole = UserRoleEnum.ADMIN_ROLE)
    public BaseResponse<Boolean> offline(@RequestParam Long id) {
        boolean ok = interfaceInfoService.offline(id);
        ThrowUtils.throwIf(!ok, ErrorCode.OPERATION_ERROR, "下线失败");
        return ResultUtils.success(true);
    }

    @PostMapping("/delete")
    @ApiOperation("删除接口（管理员，逻辑删除）")
    @AuthCheck(mustRole = UserRoleEnum.ADMIN_ROLE)
    public BaseResponse<Boolean> delete(@RequestParam Long id) {
        boolean ok = interfaceInfoService.delete(id);
        ThrowUtils.throwIf(!ok, ErrorCode.NOT_FOUND_ERROR, "接口不存在或删除失败");
        return ResultUtils.success(true);
    }
}
