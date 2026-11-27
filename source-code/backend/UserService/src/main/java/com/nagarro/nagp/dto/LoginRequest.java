package com.nagarro.nagp.dto;

public record LoginRequest(
        String email,
        String password
) {
}
