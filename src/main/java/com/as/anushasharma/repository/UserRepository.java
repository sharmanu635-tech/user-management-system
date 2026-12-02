package com.as.anushasharma.repository;

import com.as.anushasharma.entity.User;
import com.as.anushasharma.enums.UserStatusEnums;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRoles_Id(Integer roleId);

    @Query("select u.userId from User u join u.roles r join r.permissions p "
            + "where u.status = :status and p.code in :codes "
            + "group by u.userId having count(distinct p.code) = :codeCount")
    List<Integer> findUserIdsHoldingAllPermissions(
            @Param("status") UserStatusEnums status,
            @Param("codes") Collection<String> codes,
            @Param("codeCount") long codeCount);
}