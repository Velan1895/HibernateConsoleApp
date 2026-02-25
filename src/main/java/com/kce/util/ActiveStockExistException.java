package com.kce.util;

public class ActiveStockExistException extends Exception {
    private String data;

    public ActiveStockExistException(String data) {
        this.data =data;
    }
    @Override
    public String toString() {
        return data;
    }
}
