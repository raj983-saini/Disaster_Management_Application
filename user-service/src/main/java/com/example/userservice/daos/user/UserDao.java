package com.example.userservice.daos.user;

import com.example.userservice.entity.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserDao extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    User findByMobile(String mobile);
    @Query("SELECT u FROM User u WHERE u.mobile = :mobile AND (u.isDeleted = false OR u.isDeleted IS NULL)")
    User findByMobileAndIsDeletedNotTrue(String mobile);

    @Query("SELECT u FROM User u WHERE u.mobile = :mobile AND u.isDeleted = true")
    List<User> findByMobileAndIsDeletedTrue(String mobile);

    Optional<User> findById(long id);
    boolean existsByMobileAndIsBlacklistedTrue(String mobile);
}
