package com.openplatform.model.enums;

/**
 * 接口上下线状态
 */
public enum InterfaceStatusEnum {

    OFFLINE(0, "下线"),
    ONLINE(1, "上线");

    private final int value;
    private final String text;

    InterfaceStatusEnum(int value, String text) {
        this.value = value;
        this.text = text;
    }

    public int getValue() {
        return value;
    }

    public String getText() {
        return text;
    }
}
