package com.openplatform.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@TableName("interface_invoke_stat")
@Data
public class InterfaceInvokeStat implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String interfaceUrl;

    private String method;

    /** 统计日期 */
    private Date statDate;

    private Long successCount;

    private Long failCount;

    private Date createTime;

    private Date updateTime;
}