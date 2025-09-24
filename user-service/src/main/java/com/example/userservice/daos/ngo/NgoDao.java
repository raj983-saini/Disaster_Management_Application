package com.example.userservice.daos.ngo;

import com.example.userservice.entity.ngos.NgoVerifyDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NgoDao extends JpaRepository<NgoVerifyDetails ,Long> {
    Optional<NgoVerifyDetails> findByUserId(Long userId);
}
