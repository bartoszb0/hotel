package com.bd.hotelapp.user.exception;

import com.bd.hotelapp.common.exception.BusinessRuleException;

public class InvalidCurrentPasswordException extends BusinessRuleException {
    public InvalidCurrentPasswordException() {
        super("Current password is incorrect");
    }
}
