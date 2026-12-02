package com.as.anushasharma.payload;

import com.as.anushasharma.util.MessageUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserManagementResponse<T> {

    private boolean success;
    private String message;
    private T data;

    public static <T> UserManagementResponse<T> successResponse(String code, T data) {
        return UserManagementResponse.<T>builder()
                .success(true)
                .message(MessageUtil.getSuccessMessage(code))
                .data(data)
                .build();
    }

    public static <T> UserManagementResponse<T> errorResponse(String code, Object... args) {
        return UserManagementResponse.<T>builder()
                .success(false)
                .message(MessageUtil.getErrorMessage(code, args))
                .data(null)
                .build();
    }
}