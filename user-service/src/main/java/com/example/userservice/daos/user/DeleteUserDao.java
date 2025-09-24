package com.example.userservice.daos.user;

import com.example.userservice.entity.delete.DeletedUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeleteUserDao extends JpaRepository<DeletedUser,Long> {

    Optional<DeletedUser> findByInternalCode(String code);
    Optional<List<DeletedUser>> findByMobileAndStatus(String mobile, String status);
}
