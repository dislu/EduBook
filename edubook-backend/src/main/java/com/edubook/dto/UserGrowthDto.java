package com.edubook.dto;

public class UserGrowthDto {
    private String date;
    private Long users;

    public UserGrowthDto() {}

    public UserGrowthDto(String date, Long users) {
        this.date = date;
        this.users = users;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Long getUsers() {
        return users;
    }

    public void setUsers(Long users) {
        this.users = users;
    }
}