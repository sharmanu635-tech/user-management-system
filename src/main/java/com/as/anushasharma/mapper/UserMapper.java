package com.as.anushasharma.mapper;

import com.as.anushasharma.entity.Address;
import com.as.anushasharma.entity.ContactInfo;
import com.as.anushasharma.entity.Role;
import com.as.anushasharma.entity.User;
import com.as.anushasharma.entity.UserDetail;
import com.as.anushasharma.payload.UserCreateRequestDTO;
import com.as.anushasharma.payload.UserResponseDTO;
import com.as.anushasharma.payload.UserUpdateRequestDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface UserMapper {

    // ---------- entity -> response ----------

    @Mapping(target = "firstName", source = "userDetail.firstName")
    @Mapping(target = "lastName", source = "userDetail.lastName")
    @Mapping(target = "permanentLocation", source = "userDetail.address.permanentLocation")
    @Mapping(target = "tempLocation", source = "userDetail.address.tempLocation")
    @Mapping(target = "phoneNumber", source = "userDetail.contactInfo.phoneNumber")
    @Mapping(target = "secondaryEmail", source = "userDetail.contactInfo.secondaryEmail")
    @Mapping(target = "mobileNumber", source = "userDetail.contactInfo.mobileNumber")
    @Mapping(target = "roles", source = "roles", qualifiedByName = "roleNames")
    UserResponseDTO toResponse(User user);

    List<UserResponseDTO> toResponseList(List<User> users);

    @Named("roleNames")
    default List<String> roleNames(Set<Role> roles) {
        if (roles == null) {
            return List.of();
        }
        return roles.stream().map(Role::getName).sorted().toList();
    }

    // ---------- create request -> entities ----------

    @Mapping(target = "addressId", ignore = true)
    Address toAddress(UserCreateRequestDTO request);

    @Mapping(target = "contactInfoId", ignore = true)
    ContactInfo toContactInfo(UserCreateRequestDTO request);

    @Mapping(target = "userDetailId", ignore = true)
    @Mapping(target = "address", ignore = true)
    @Mapping(target = "contactInfo", ignore = true)
    UserDetail toUserDetail(UserCreateRequestDTO request);

    // ---------- update request -> existing entities ----------

    @Mapping(target = "addressId", ignore = true)
    void updateAddress(UserUpdateRequestDTO request, @MappingTarget Address address);

    @Mapping(target = "contactInfoId", ignore = true)
    void updateContactInfo(UserUpdateRequestDTO request, @MappingTarget ContactInfo contactInfo);

    @Mapping(target = "userDetailId", ignore = true)
    @Mapping(target = "address", ignore = true)
    @Mapping(target = "contactInfo", ignore = true)
    void updateUserDetail(UserUpdateRequestDTO request, @MappingTarget UserDetail userDetail);
}