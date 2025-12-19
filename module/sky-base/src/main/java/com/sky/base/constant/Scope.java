package com.sky.base.constant;

import com.sky.base.service.LogMessage;

public class Scope {
    public static final ScopedValue<LogMessage> CURRENT_LOG_MESSAGE = ScopedValue.newInstance();
}
