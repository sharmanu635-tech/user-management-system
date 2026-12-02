package com.as.anushasharma.exception;

import com.as.anushasharma.util.MessageUtil;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class UserManagementException extends Exception {

    private final String code;
    private final HttpStatus status;
    private final Object[] args;

    public UserManagementException(String code, Object... args) {
        super(MessageUtil.getErrorMessage(code, args));
        this.code = code;
        this.status = MessageUtil.getErrorStatus(code);
        this.args = args;
    }
}