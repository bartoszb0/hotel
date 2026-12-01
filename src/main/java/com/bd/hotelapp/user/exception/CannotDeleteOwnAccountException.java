package com.bd.hotelapp.user.exception;

import com.bd.hotelapp.common.exception.BusinessRuleException;

public class CannotDeleteOwnAccountException extends BusinessRuleException {
    public CannotDeleteOwnAccountException() {
        super("You cannot delete your own account");
    }
}
