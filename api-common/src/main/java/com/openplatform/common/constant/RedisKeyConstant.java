package com.openplatform.common.constant;

/**
 * 成功：invoke:stat:success:{yyyy-MM-dd}:{METHOD}:{path}
 * 失败：invoke:stat:fail:{yyyy-MM-dd}:{METHOD}:{path}
 * 脏集合：invoke:stat:dirty
 */
public final class RedisKeyConstant {

    private RedisKeyConstant() {
    }

    public static final String INVOKE_SUCCESS_PREFIX = "invoke:stat:success:";
    public static final String INVOKE_FAIL_PREFIX = "invoke:stat:fail:";
    public static final String INVOKE_STAT_DIRTY_SET = "invoke:stat:dirty";
}