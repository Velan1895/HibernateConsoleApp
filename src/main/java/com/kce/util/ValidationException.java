package com.kce.util;

public class ValidationException extends Exception{
	private String data;
public ValidationException(String data) {
    this.data = data;
}
@Override
 public String toString() {
	    return data;
	
}

}
