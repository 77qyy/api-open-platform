package com.openplatform.model.vo.stat;

import lombok.Data;

import java.util.Date;

@Data
public class InterfaceInvokeStatVO {
    private String interfaceUrl;
    private String method;
    private Date statDate;
    private Long successCount;
    private Long failCount;
}