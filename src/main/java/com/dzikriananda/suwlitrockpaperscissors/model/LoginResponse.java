package com.dzikriananda.suwlitrockpaperscissors.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponse {
    public String userId;
    public String username;
    public String email;
    public String token;

    public LoginResponse(
            String userId,
            String username,
            String email,
            String token
    ) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.token = token;
    }
}
