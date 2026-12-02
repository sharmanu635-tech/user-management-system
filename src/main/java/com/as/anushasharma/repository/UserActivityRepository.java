package com.as.anushasharma.repository;

import com.as.anushasharma.entity.UserActivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserActivityRepository extends JpaRepository<UserActivity, Integer> {

    List<UserActivity> findByUser_UserIdOrderByPerformedAtDesc(Integer userId);
}