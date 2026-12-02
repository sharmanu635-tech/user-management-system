package com.as.anushasharma.repository;

import com.as.anushasharma.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PermissionRepository extends JpaRepository<Permission, Integer> {

    Optional<Permission> findByCode(String code);

    List<Permission> findByCodeIn(Collection<String> codes);

    @Query("select distinct p.code from User u join u.roles r join r.permissions p where u.email = :email")
    List<String> findPermissionCodesByUserEmail(@Param("email") String email);
}