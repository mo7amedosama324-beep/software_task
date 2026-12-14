package com.example.orders;

public class RestaurantServiceUnavailableException extends RuntimeException {
    public RestaurantServiceUnavailableException(Throwable cause) {
        super(cause);
    }
}
