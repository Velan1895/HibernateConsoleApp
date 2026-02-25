package com.kce.util;

public class LowStockException extends Exception {
    private String data;

    public LowStockException(String data) {
        this.data = data;
    }
    @Override
    public String toString() {
        return data;
    }
}
