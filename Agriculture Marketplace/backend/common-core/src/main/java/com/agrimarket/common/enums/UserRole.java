package com.agrimarket.common.enums;

public enum UserRole {
    FARMER,
    WHOLESALER,
    RETAILER,
    CUSTOMER,
    ADMIN;

    public boolean isBuyer() {
        return this == WHOLESALER || this == RETAILER || this == CUSTOMER;
    }
}
