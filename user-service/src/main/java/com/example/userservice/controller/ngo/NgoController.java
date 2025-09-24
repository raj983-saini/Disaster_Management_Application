package com.example.userservice.controller.ngo;

import com.example.userservice.dtos.ngo.NgoVerifyDetailsDto;
import com.example.userservice.entity.user.User;
import com.example.userservice.manager.ngo.NgoManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ngo")
public class NgoController {
private final NgoManager ngoManager;

    public NgoController(NgoManager ngoManager) {
        this.ngoManager = ngoManager;
    }
    private ResponseEntity<?> saveNgo(@RequestAttribute User user , @RequestBody NgoVerifyDetailsDto ngoVerifyDetailsDto){
        return ResponseEntity.ok(ngoManager.saveOrUpdateNgoDetails(user,ngoVerifyDetailsDto));
    }
}
