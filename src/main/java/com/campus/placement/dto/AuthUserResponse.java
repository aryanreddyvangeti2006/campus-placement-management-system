package com.campus.placement.dto;

import com.campus.placement.entity.enums.Role;

public class AuthUserResponse {

    private Long userId;
    private Long profileId;
    private String email;
    private String fullName;
    private Role role;

    public AuthUserResponse() {
    }

    public AuthUserResponse(Long userId, Long profileId, String email, String fullName, Role role) {
        this.userId = userId;
        this.profileId = profileId;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getProfileId() {
        return profileId;
    }

    public void setProfileId(Long profileId) {
        this.profileId = profileId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
