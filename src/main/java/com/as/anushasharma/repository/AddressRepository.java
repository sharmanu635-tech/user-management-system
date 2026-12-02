package com.as.anushasharma.repository;

import com.as.anushasharma.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, Integer> {
}