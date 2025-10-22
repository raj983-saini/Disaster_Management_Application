package com.example.userservice.manager.auth;

import com.example.userservice.enums.user.UserRole;
import com.example.shared_lib.expections.CustomException;
import com.example.shared_lib.utils.StringUtils;
import com.example.userservice.dtos.delete.IntentDeleteDto;
import com.example.userservice.dtos.delete.VerifyDeleteDto;
import com.example.userservice.dtos.intent.IntentDto;
import com.example.userservice.dtos.intent.UserCreateDto;
import com.example.userservice.dtos.intent.VerifyOtpRequest;
import com.example.userservice.entity.delete.DeletedUser;
import com.example.userservice.entity.user.User;
import com.example.userservice.entity.user.UserAuth;
import com.example.userservice.entity.user.UserTokens;
import com.example.userservice.enums.auth.AuthProvider;
import com.example.userservice.process.auth.AbstractProcessAuth;
import com.example.userservice.service.auth.DeleteUserService;
import com.example.userservice.service.auth.ProcessorFactory;
import com.example.userservice.service.auth.UserAuthService;
import com.example.userservice.service.auth.UserService;
import com.example.userservice.service.token.UserTokenService;
import com.example.userservice.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.example.shared_lib.constants.WhileListing.WHITELISTING;
import static com.example.userservice.enums.auth.LoginStatusEnum.*;
import static java.util.Objects.nonNull;

@Service
@Slf4j
public class AuthManager {

    private final UserAuthService userAuthService;
    private final UserService userService;
    private final DeleteUserService deleteUserService;
    private final ProcessorFactory processorFactory;
    private final UserTokenService userTokenService;

    public AuthManager(UserAuthService userAuthService, UserService userService, DeleteUserService deleteUserService,
            ProcessorFactory processorFactory, UserTokenService userTokenService) {
        this.userAuthService = userAuthService;
        this.userService = userService;
        this.deleteUserService = deleteUserService;
        this.processorFactory = processorFactory;
        this.userTokenService = userTokenService;
    }

    public String getIntent(IntentDto intentDto) throws Exception {
        if (!nonNull(intentDto.getAuthProvider())) {
            intentDto.setAuthProvider(AuthProvider.LOCAL);
        }

        String internalCode = StringUtils.generateKeyword(12);
        UserAuth userAuth = new UserAuth();
        userAuth.setStatus(INTIATE.name());
        userAuth.setCode(internalCode);
        userAuth.setExpiredAt(LocalDateTime.now().plusMinutes(5L));
        userAuth.setPassword(intentDto.getPassword());

        log.info("User Auth Details  {}", userAuth.toString());

            if (WHITELISTING.contains(intentDto.getIdentifier())) {
                userAuth.setInternalToken("1234");
            } else {
                String code = StringUtils.generateOTP();
                log.info(" code   {}", code);
                userAuth.setInternalToken(code);
        }

        if (intentDto.getIdentifier().matches("^91\\d{10}$")) {
            intentDto.setAuthProvider(AuthProvider.SMS);
            userAuth.setMobile(intentDto.getIdentifier());
        } else if (intentDto.getIdentifier().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            userAuth.setEmail(intentDto.getIdentifier());
            intentDto.setAuthProvider(AuthProvider.EMAIL);
        }
        userAuth.setChannel(intentDto.getAuthProvider().name());

        log.info("User Auth Details  {}", userAuth.toString());
        AbstractProcessAuth processor = processorFactory.getProcessor(intentDto.getAuthProvider());
        return processor.getIntent(userAuth);
    }

    public Map<String, Object> verifyOtp(VerifyOtpRequest verifyOtpDto) throws CustomException {
        Map<String, Object> response = new HashMap<>();

        UserAuth userAuth = validateUserAuth(verifyOtpDto);
        User user = ensureUserExists(userAuth.getMobile());
        updateUserAuthStatus(userAuth, user);

        UserTokens userTokens = generateAndSaveTokens(user);

        response.put("status", userTokens.getStatus());
        response.put("token", userTokens.getAccessToken());
        response.put("refresh_token", userTokens.getRefreshToken());
        response.put("role", user.getUserRole() != null ? user.getUserRole().name() : null);
        response.put("is_verified", Boolean.TRUE.equals(user.getIsVerified()));
        response.put("userId",user.getId());
        response.put("verification_status",
                user.getVerificationStatus() != null ? user.getVerificationStatus().name() : "NOT_SUBMITTED");

        return response;
    }

    private UserAuth validateUserAuth(VerifyOtpRequest verifyOtpDto) throws CustomException {
        UserAuth userAuth = userAuthService.getByCode(verifyOtpDto.getCode());

        if (userAuth == null || !PENDING.name().equals(userAuth.getStatus())) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "we are experiencing technical issues, try again");
        }

        if (!verifyOtpDto.getOtp().equals(userAuth.getInternalToken())) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "oops, wrong otp. try again");
        }

        if (!LocalDateTime.now().isBefore(userAuth.getExpiredAt())) {
            throw new CustomException(HttpStatus.UNAUTHORIZED, "otp expired, please request a new one");
        }

        return userAuth;
    }

    private void updateUserAuthStatus(UserAuth userAuth, User user) {
        userAuth.setUserId(user.getId());
        userAuth.setStatus(VERIFIED.name());
        userAuthService.saveAuth(userAuth);
    }

    private User ensureUserExists(String mobile) throws CustomException {
        User user = userService.getUserByMobileAndNotDeleted(mobile);

        if (user == null) {
            var pastDeletedUser = deleteUserService.getDeletedUserByMobile(mobile);
            user = new User();
            user.setMobile(mobile);
            user.setUid(UUID.randomUUID().toString().replace("-", "").toUpperCase());
            userService.saveUser(user);
        }
        return user;
    }

    public UserTokens generateAndSaveTokens(User user) {
        String accessToken = JwtUtil.generateToken(user, 1000L * 60 * 60 * 24 * 30);
        String refreshToken = JwtUtil.generateRefreshToken(user, 1000L * 60 * 60 * 24 * 100);

        UserTokens userTokens = new UserTokens();
        userTokens.setUserId(user.getId());
        userTokens.setAccessToken(accessToken);
        userTokens.setRefreshToken(refreshToken);
        userTokens.setStatus("VERIFIED");
        userTokens.setAccessTokenExpiration(LocalDateTime.now().plusDays(30));
        userTokens.setRefreshTokenExpiration(LocalDateTime.now().plusDays(100));

        userTokenService.saveToken(userTokens);
        return userTokens;
    }

    @Cacheable(value = "user-profiles", key = "#userId", unless = "#result == null")
    public User getUserById(Long userId) throws CustomException {
        log.debug("Fetching user profile from database for userId: {}", userId);
        return userService.getUserByUserId(userId)
                .orElseThrow(() -> new CustomException(HttpStatus.UNAUTHORIZED, "User not found!"));
    }

    public String getDeleteIntent(IntentDeleteDto intentDeleteDto, User user) throws Exception {
        if (nonNull(user)) {
            String internalCode = StringUtils.generateKeyword(12);
            var deleteUser = new DeletedUser();
            deleteUser.setMobile(user.getMobile());
            deleteUser.setUid(UUID.randomUUID().toString().replace("-", "").toUpperCase());
            deleteUser.setStatus(INTIATE.name());
            if (intentDeleteDto.getChannel().equals(AuthProvider.SMS)) {
                if (WHITELISTING.contains(user.getMobile())) {
                    deleteUser.setInternalToken("1234");
                } else {
                    String code = StringUtils.generateOTP();
                    deleteUser.setInternalToken(code);
                }
            } else {
                deleteUser.setInternalToken(2 + String.valueOf(deleteUser.getId()));
            }
            deleteUser.setInternalCode(internalCode);
            deleteUser.setExpirationTime(LocalDateTime.now(ZoneId.of("Asia/Kolkata")).plusMinutes(5L));
            deleteUserService.deleteUser(deleteUser);
            AbstractProcessAuth processor = processorFactory.getProcessor(AuthProvider.SMS);
            return processor.getIntent(deleteUser);
        } else {
            throw new CustomException(HttpStatus.INTERNAL_SERVER_ERROR, "User not present");
        }
    }

    public Map<String, Object> deleteUser(VerifyDeleteDto verifyOtpRequest, User user) throws CustomException {
        if (nonNull(user)) {
            Map<String, Object> response = new HashMap<>();

            var deleteUser = validateDeleteUser(verifyOtpRequest);
            if (nonNull(deleteUser)) {
                var userExists = ensureUserExist(deleteUser.getMobile());
                if (userExists) {
                    updatedDeletedUserStatus(deleteUser);
                    markUserAsDeleted(user);
                }
                response.put("status", deleteUser.getStatus());
                return response;
            } else {
                throw new CustomException(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong");
            }
        } else {
            throw new CustomException(HttpStatus.INTERNAL_SERVER_ERROR, "User not present");
        }
    }

    private void updatedDeletedUserStatus(DeletedUser deleteUser) {
        deleteUser.setStatus("SUCCESS");
        deleteUserService.deleteUser(deleteUser);
    }

    private void markUserAsDeleted(User user) {
        user.setMobile(null);
        user.setIsDeleted(true);
        userService.saveUser(user);
    }

    private DeletedUser validateDeleteUser(VerifyDeleteDto verifyDeleteDto) throws CustomException {
        var user = deleteUserService.getUserByInternalCode(verifyDeleteDto.getCode());

        if (user.isPresent()) {
            if (!PENDING.name().equals(user.get().getStatus())) {
                throw new CustomException(HttpStatus.BAD_REQUEST, "we are experiencing technical issues, try again");
            }

            if (!verifyDeleteDto.getOtp().equals(user.get().getInternalToken())) {
                throw new CustomException(HttpStatus.BAD_REQUEST, "oops, wrong otp. try again");
            }

            if (!LocalDateTime.now().isBefore(user.get().getExpirationTime())) {
                throw new CustomException(HttpStatus.UNAUTHORIZED, "otp expired, please request a new one");
            }
        }
        return user.orElse(null);
    }

    private boolean ensureUserExist(String mobile) {
        User user = userService.getUserByMobileAndNotDeleted(mobile);
        return user != null;
    }

    @CacheEvict(value = {"user-profiles", "user-roles"}, key = "#id")
    public String updateUser(UserCreateDto userDetails, Long id) {
        Optional<User> byId = userService.getUserByUserId(id);
        User user = byId.get();
        user.setEmail(userDetails.getEmail());
        user.setName(userDetails.getName());
        user.setUserRole(userDetails.getRole());
        user.setDob(userDetails.getDob());
        user.setProfileUrl(userDetails.getProfileUrl());
        userService.saveUser(user);
        log.debug("Evicted cache for user profile and roles for userId: {}", id);
        return "auth details update successfully";
    }
    
    @CacheEvict(value = {"user-profiles", "user-roles"}, key = "#id")
    public String updateUserRole(UserRole userRole, Long id) {
        Optional<User> byId = userService.getUserByUserId(id);
        User user = byId.get();
        user.setUserRole(userRole);
        user.setIsVerified(true);
        userService.saveUser(user);
        log.debug("Evicted cache for user profile and roles for userId: {}", id);
        return "auth role update successfully";
    }
}