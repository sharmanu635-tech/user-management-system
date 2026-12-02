package com.as.anushasharma.util;

public class Constants {

    private Constants() {
    }

    public static final int MAX_FAILED_LOGIN_ATTEMPTS = 5;

    public static final int LOCK_DURATION_MINUTES = 15;

    public static final int DEFAULT_PAGE_SIZE = 10;

    public static final int MAX_PAGE_SIZE = 100;

    public static final int PASSWORD_RESET_TOKEN_EXPIRY_MINUTES = 10;

    public static final int PASSWORD_SETUP_TOKEN_EXPIRY_MINUTES = 24 * 60;

    // the password policy is a single row, this is its id
    public static final int PASSWORD_POLICY_ID = 1;
}