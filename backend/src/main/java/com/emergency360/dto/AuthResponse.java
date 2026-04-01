package com.emergency360.dto;

import com.emergency360.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Returned after a successful register or login. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private Long   id;
    private String name;
    private String email;
    private Role   role;
    private String message;
}
