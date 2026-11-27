package com.nagarro.nagp.dto;

import lombok.*;

@Getter
@Setter
@ToString(exclude = "password")
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    private String organizationName;
    private String tenantSlug;
    private String fullName;
    private String email;
    private String password;
}
