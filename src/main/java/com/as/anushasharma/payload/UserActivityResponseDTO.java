package com.as.anushasharma.payload;

import com.as.anushasharma.enums.UserActivityAction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserActivityResponseDTO {

    private Integer activityId;
    private Integer userId;
    private UserActivityAction action;
    private String reason;
    private String performedBy;
    private LocalDateTime performedAt;
}