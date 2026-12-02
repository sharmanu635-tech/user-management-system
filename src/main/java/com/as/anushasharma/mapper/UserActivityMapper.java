package com.as.anushasharma.mapper;

import com.as.anushasharma.entity.UserActivity;
import com.as.anushasharma.payload.UserActivityResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserActivityMapper {

    @Mapping(target = "userId", source = "user.userId")
    UserActivityResponseDTO toResponse(UserActivity activity);

    List<UserActivityResponseDTO> toResponseList(List<UserActivity> activities);
}