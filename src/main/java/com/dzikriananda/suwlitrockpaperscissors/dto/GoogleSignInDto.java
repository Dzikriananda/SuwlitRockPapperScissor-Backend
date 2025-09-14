package com.dzikriananda.suwlitrockpaperscissors.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
@ToString
public class GoogleSignInDto {
    @NotEmpty(message = "Token Shouldnt empty")
    private String googleIdToken;

}
