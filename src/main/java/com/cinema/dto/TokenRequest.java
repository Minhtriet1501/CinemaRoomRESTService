package com.cinema.dto;

import java.util.UUID;

public class TokenRequest {
    private UUID token;

    public UUID getToken() { return token; }
    public void setToken(UUID token) {
        this.token = token; }
}
