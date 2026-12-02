package com.as.anushasharma.payload;

import com.as.anushasharma.enums.UserStatusEnums;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {

    private Integer userId;
    private String email;
    private UserStatusEnums status;
    private List<String> roles;
    private String firstName;
    private String lastName;
    private String permanentLocation;
    private String tempLocation;
    private String phoneNumber;
    private String secondaryEmail;
    private String mobileNumber;
}