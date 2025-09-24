package com.example.userservice.daos.token;

import com.example.userservice.entity.user.UserTokens;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserTokensDao extends JpaRepository<UserTokens,Long> {
    Optional<UserTokens> findByAccessToken(String accessToken);
    Optional<UserTokens> findFirstByAccessToken(String accessToken);
    Optional<UserTokens> findByRefreshTokenAndStatus(String refreshToken, String status);
}
