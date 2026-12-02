package com.as.anushasharma.repository;

import com.as.anushasharma.entity.ContactInfo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactInfoRepository extends JpaRepository<ContactInfo, Integer> {

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByPhoneNumberAndContactInfoIdNot(String phoneNumber, Integer contactInfoId);

    boolean existsByMobileNumber(String mobileNumber);

    boolean existsByMobileNumberAndContactInfoIdNot(String mobileNumber, Integer contactInfoId);
}