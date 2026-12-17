package com.openplatform.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@TableName(value = "app")
@Data
public class App implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String appDesc;

    private String accessKey;

    private String secretKey;

    private Long userId;

    private Integer status;

    private Date createTime;

    private Date updateTime;

    @TableLogic
    private Integer isDelete;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
