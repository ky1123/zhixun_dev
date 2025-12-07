package com.zhixun.demo.Repository;

import com.zhixun.demo.Entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin,Integer> {
    Optional<Admin> findByAdminName(String adminName);
    boolean existsByAdminName(String adminName);
}
