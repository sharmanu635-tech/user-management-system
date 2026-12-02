package com.as.anushasharma.mapper;

import com.as.anushasharma.entity.PasswordPolicy;
import com.as.anushasharma.payload.PasswordPolicyRequestDTO;
import com.as.anushasharma.payload.PasswordPolicyResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PasswordPolicyMapper {

    PasswordPolicyResponseDTO toResponse(PasswordPolicy policy);

    @Mapping(target = "id", ignore = true)
    PasswordPolicy toEntity(PasswordPolicyRequestDTO request);

    @Mapping(target = "id", ignore = true)
    void updateEntity(PasswordPolicyRequestDTO request, @MappingTarget PasswordPolicy policy);
}