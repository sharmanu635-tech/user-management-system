package com.as.anushasharma.payload;

import com.as.anushasharma.enums.UserStatusEnums;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDTO {

    private Integer userId;
    private String email;
    private UserStatusEnums status;
    private String token;
}