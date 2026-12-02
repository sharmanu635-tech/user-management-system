package com.as.anushasharma.util;

import com.as.anushasharma.exception.UserManagementException;

public class GenericExceptions {

    private GenericExceptions() {
    }

    // ----- User related -----
    public static UserManagementException userNotFound(Object userId) {
        return new UserManagementException("USR001", userId);
    }

    public static UserManagementException emailAlreadyExists(Object email) {
        return new UserManagementException("USR002", email);
    }

    public static UserManagementException userAlreadyDeleted(Object userId) {
        return new UserManagementException("USR003", userId);
    }

    public static UserManagementException phoneNumberAlreadyExists(Object phoneNumber) {
        return new UserManagementException("USR004", phoneNumber);
    }

    public static UserManagementException cannotUpdateDeletedUser(Object userId) {
        return new UserManagementException("USR005", userId);
    }

    public static UserManagementException cannotChangeStatusOfDeletedUser(Object userId) {
        return new UserManagementException("USR006", userId);
    }

    public static UserManagementException statusAlreadySet(Object status) {
        return new UserManagementException("USR007", status);
    }

    public static UserManagementException passwordTooShort(Object minLength) {
        return new UserManagementException("USR008", minLength);
    }

    public static UserManagementException userDetailNotFound(Object userId) {
        return new UserManagementException("USR009", userId);
    }

    public static UserManagementException addressNotFound(Object userId) {
        return new UserManagementException("USR010", userId);
    }

    public static UserManagementException contactInfoNotFound(Object userId) {
        return new UserManagementException("USR011", userId);
    }

    public static UserManagementException invalidUserId(Object userId) {
        return new UserManagementException("USR012", userId);
    }

    public static UserManagementException secondaryEmailSameAsPrimary(Object email) {
        return new UserManagementException("USR013", email);
    }

    public static UserManagementException mobileNumberAlreadyExists(Object mobileNumber) {
        return new UserManagementException("USR014", mobileNumber);
    }

    // ----- Pagination / sorting related -----
    public static UserManagementException invalidSortField(Object sortBy, Object allowedFields) {
        return new UserManagementException("USR015", sortBy, allowedFields);
    }

    public static UserManagementException invalidPagination(Object page, Object size) {
        return new UserManagementException("USR016", page, size);
    }

    public static UserManagementException invalidSortDirection(Object sortDir) {
        return new UserManagementException("USR017", sortDir);
    }

    // ----- Block / unblock related -----
    public static UserManagementException userAlreadyBlocked(Object userId) {
        return new UserManagementException("USR018", userId);
    }

    public static UserManagementException userAlreadyActive(Object userId) {
        return new UserManagementException("USR019", userId);
    }

    public static UserManagementException cannotBlockDeletedUser(Object userId) {
        return new UserManagementException("USR020", userId);
    }

    public static UserManagementException cannotUnblockDeletedUser(Object userId) {
        return new UserManagementException("USR021", userId);
    }

    // ----- Password policy related -----
    public static UserManagementException passwordTooLong(Object maxLength) {
        return new UserManagementException("USR022", maxLength);
    }

    public static UserManagementException passwordMissingUppercase() {
        return new UserManagementException("USR023");
    }

    public static UserManagementException passwordMissingLowercase() {
        return new UserManagementException("USR024");
    }

    public static UserManagementException passwordMissingDigit() {
        return new UserManagementException("USR025");
    }

    public static UserManagementException passwordMissingSpecialCharacter() {
        return new UserManagementException("USR026");
    }

    public static UserManagementException passwordContainsWhitespace() {
        return new UserManagementException("USR027");
    }

    public static UserManagementException passwordContainsEmail() {
        return new UserManagementException("USR028");
    }

    // ----- Role assignment related -----
    public static UserManagementException cannotAssignRolesToDeletedUser(Object userId) {
        return new UserManagementException("USR029", userId);
    }

    public static UserManagementException cannotChangeOwnRoles() {
        return new UserManagementException("USR030");
    }

    // ----- Auth related -----
    public static UserManagementException invalidCredentials() {
        return new UserManagementException("AUTH001");
    }

    public static UserManagementException accountLocked(Object minutesRemaining) {
        return new UserManagementException("AUTH002", minutesRemaining);
    }

    public static UserManagementException accountNotActive(Object status) {
        return new UserManagementException("AUTH003", status);
    }

    public static UserManagementException accountBlockedByAdmin() {
        return new UserManagementException("AUTH004");
    }

    public static UserManagementException invalidResetToken() {
        return new UserManagementException("AUTH005");
    }

    public static UserManagementException resetTokenExpired() {
        return new UserManagementException("AUTH006");
    }

    public static UserManagementException resetTokenAlreadyUsed() {
        return new UserManagementException("AUTH007");
    }

    public static UserManagementException currentPasswordIncorrect() {
        return new UserManagementException("AUTH008");
    }

    public static UserManagementException newPasswordSameAsCurrent() {
        return new UserManagementException("AUTH009");
    }

    // ----- Role / permission related -----
    public static UserManagementException roleNotFound(Object roleId) {
        return new UserManagementException("ROL001", roleId);
    }

    public static UserManagementException roleNameAlreadyExists(Object name) {
        return new UserManagementException("ROL002", name);
    }

    public static UserManagementException roleRequiresPermission() {
        return new UserManagementException("ROL003");
    }

    public static UserManagementException permissionNotFound(Object code) {
        return new UserManagementException("ROL004", code);
    }

    public static UserManagementException roleAssignedToUsers(Object roleId) {
        return new UserManagementException("ROL005", roleId);
    }

    public static UserManagementException userRequiresRole() {
        return new UserManagementException("ROL006");
    }

    public static UserManagementException roleManagerRequired() {
        return new UserManagementException("ROL007");
    }

    // ----- Password policy setup related -----
    public static UserManagementException passwordPolicyNotFound() {
        return new UserManagementException("POL001");
    }

    public static UserManagementException passwordPolicyMinExceedsMax(Object minLength, Object maxLength) {
        return new UserManagementException("POL002", minLength, maxLength);
    }

    public static UserManagementException passwordPolicyMinTooShort(Object minLength, Object requiredTypes) {
        return new UserManagementException("POL003", minLength, requiredTypes);
    }

    public static UserManagementException passwordPolicyAlreadyExists() {
        return new UserManagementException("POL004");
    }
}