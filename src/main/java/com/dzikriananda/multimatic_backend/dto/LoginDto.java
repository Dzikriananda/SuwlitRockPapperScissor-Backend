package com.dzikriananda.multimatic_backend.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
@ToString
public class LoginDto {
    private String username;
    private String email;
    @NotEmpty(message = "Password should not be empty")
    private String password; // Always required

}

