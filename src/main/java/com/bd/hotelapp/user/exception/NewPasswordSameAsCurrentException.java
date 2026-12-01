package com.bd.hotelapp.user.exception;

import com.bd.hotelapp.common.exception.BusinessRuleException;

public class NewPasswordSameAsCurrentException extends BusinessRuleException {
    public NewPasswordSameAsCurrentException() {
        super("New password must be different from the current one");
    }
}
