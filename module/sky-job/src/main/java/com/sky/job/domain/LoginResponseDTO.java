package com.sky.job.domain;

public class LoginResponseDTO {
    private String token;
    private UserDTO user;
    private Long expiresIn;


    public LoginResponseDTO(String token, UserDTO user, Long expiresIn) {
        this.token = token;
        this.user = user;
        this.expiresIn = expiresIn;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }

    @Override
    public String toString() {
        return "LoginResponseDTO{" +
                "token='" + token + '\'' +
                ", user=" + user +
                ", expiresIn=" + expiresIn +
                '}';
    }
}
