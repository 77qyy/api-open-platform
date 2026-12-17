package com.openplatform.controller;

import com.openplatform.common.BaseResponse;
import com.openplatform.common.ErrorCode;
import com.openplatform.common.ResultUtils;
import com.openplatform.exception.ThrowUtils;
import com.openplatform.model.dto.app.AppAddRequest;
import com.openplatform.model.dto.app.AppUpdateRequest;
import com.openplatform.model.entity.User;
import com.openplatform.model.vo.app.AppCreateVO;
import com.openplatform.model.vo.app.AppVO;
import com.openplatform.service.AppService;
import com.openplatform.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/app")
@Slf4j
@Api(tags = "应用模块")
public class AppController {

    @Resource
    private UserService userService;

    @Resource
    private AppService appService;

    @PostMapping("/add")
    @ApiOperation("应用创建")
    public BaseResponse<AppCreateVO> appAdd(@Valid @RequestBody AppAddRequest appAddRequest,
                                            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Long userId = loginUser.getId();
        AppCreateVO appCreateVO = appService.add(appAddRequest, userId);
        return ResultUtils.success(appCreateVO);
    }

    @GetMapping("/list")
    @ApiOperation("应用列表")
    public BaseResponse<List<AppVO>> appList(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Long userId = loginUser.getId();
        List<AppVO> appVOList = appService.list(userId);
        return ResultUtils.success(appVOList);
    }

    @PostMapping("/update")
    @ApiOperation("修改应用")
    public BaseResponse<Integer> appUpdate(@Valid @RequestBody AppUpdateRequest appUpdateRequest,
                                         HttpServletRequest request) {
        appUpdateRequest.setUserId(userService.getLoginUser(request).getId());

        Integer count = appService.update(appUpdateRequest);
        ThrowUtils.throwIf(count == null || count < 1, ErrorCode.NOT_FOUND_ERROR, "应用不存在或无权修改");
        return ResultUtils.success(count);
    }

    @PostMapping("/delete")
    @ApiOperation("删除应用")
    public BaseResponse<Boolean> appDelete(@RequestParam Long id,
                                           HttpServletRequest request) {
        Long userId = userService.getLoginUser(request).getId();
        Boolean flag = appService.delete(id, userId);

        ThrowUtils.throwIf(!flag, ErrorCode.NOT_FOUND_ERROR, "应用不存在或无权删除");
        return ResultUtils.success(true);
    }

    @PostMapping("/online")
    @ApiOperation("应用上线")
    public BaseResponse<Boolean> appOnline(@RequestParam Long id,
                                           HttpServletRequest request) {
        Long userId = userService.getLoginUser(request).getId();
        Boolean flag = appService.online(id, userId);
        ThrowUtils.throwIf(!flag, ErrorCode.NOT_FOUND_ERROR, "应用不存在或无权上线");
        return ResultUtils.success(true);
    }

    @PostMapping("/offline")
    @ApiOperation("应用下线")
    public BaseResponse<Boolean> appOffline(@RequestParam Long id,
                                            HttpServletRequest request) {
        Long userId = userService.getLoginUser(request).getId();
        Boolean flag = appService.offline(id, userId);
        ThrowUtils.throwIf(!flag, ErrorCode.NOT_FOUND_ERROR, "应用不存在或无权下线");
        return ResultUtils.success(true);
    }

    @PostMapping("/key/reset")
    @ApiOperation("重置密钥")
    public BaseResponse<AppCreateVO> appReset(@RequestParam Long id,
                                              HttpServletRequest request) {
        Long userId = userService.getLoginUser(request).getId();
        return ResultUtils.success(appService.reset(id, userId));
    }
}
