package com.example.userservice.service.auth;


import com.example.userservice.daos.user.DeleteUserDao;
import com.example.userservice.entity.delete.DeletedUser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DeleteUserService {

    private final DeleteUserDao deleteUserDao;

    public DeleteUserService(DeleteUserDao deleteUserDao) {
        this.deleteUserDao = deleteUserDao;
    }

    public Optional<DeletedUser> getUserByInternalCode(String code) {return deleteUserDao.findByInternalCode(code);}
    public Optional<List<DeletedUser>> getDeletedUserByMobile(String mobile) {
        return deleteUserDao.findByMobileAndStatus(mobile, "SUCCESS");
    }
    public void deleteUser(DeletedUser user) {
        deleteUserDao.save(user);
    }
}
