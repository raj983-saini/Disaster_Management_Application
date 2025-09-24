package com.example.userservice.service.ngo;

import com.example.userservice.daos.ngo.NgoDao;
import com.example.userservice.entity.ngos.NgoVerifyDetails;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class NgoService {
private final NgoDao ngoDao;

    public NgoService(NgoDao ngoDao) {
        this.ngoDao = ngoDao;
    }
    public NgoVerifyDetails saveNgo(NgoVerifyDetails ngoVerifyDetails){
    return  ngoDao.save(ngoVerifyDetails);
    }
    public Optional<NgoVerifyDetails> getById(Long userId) {
        return ngoDao.findByUserId(userId);
    }

}
