package com.medicore.hms.dto;

import com.medicore.hms.entity.Role;
import com.medicore.hms.entity.User;

public record UserView(Long id, String name, String email, Role role, String phone) {
    public static UserView of(User u) {
        return new UserView(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.getPhone());
    }
}
