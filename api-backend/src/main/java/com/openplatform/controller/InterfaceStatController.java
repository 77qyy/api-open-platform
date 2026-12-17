package com.openplatform.controller;

import com.openplatform.common.BaseResponse;
import com.openplatform.common.ResultUtils;
import com.openplatform.model.vo.stat.InterfaceInvokeStatVO;
import com.openplatform.service.InterfaceInvokeStatService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/interface/stat")
@Api(tags = "接口调用统计")
public class InterfaceStatController {

    @Resource
    private InterfaceInvokeStatService interfaceInvokeStatService;

    @GetMapping("/summary")
    @ApiOperation("近 N 天接口调用汇总")
    public BaseResponse<List<InterfaceInvokeStatVO>> summary(
            @RequestParam(defaultValue = "7") Integer days) {
        return ResultUtils.success(interfaceInvokeStatService.listRecentDays(days));
    }
}