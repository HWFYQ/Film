package com.film.common.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 演职人员实体类
 */
@Data
public class CastMember implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String role;
    private String avatar;

    public CastMember() {
    }

    public CastMember(String name, String role, String avatar) {
        this.name = name;
        this.role = role;
        this.avatar = avatar;
    }
}
