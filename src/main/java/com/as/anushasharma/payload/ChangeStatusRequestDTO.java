package com.as.anushasharma.payload;

import com.as.anushasharma.enums.UserStatusEnums;
import jakarta.validation.constraints.NotNull;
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
public class ChangeStatusRequestDTO {

    @NotNull(message = "Status is required")
    private UserStatusEnums status;
}