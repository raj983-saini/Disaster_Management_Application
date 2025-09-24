package com.example.userservice.handle;

import org.springframework.stereotype.Service;

@Service
public class SmsHandle {

    public  String sendSms(){
//        ProviderResponseDto responseDto = new ProviderResponseDto();
//
//        try {
//            String msg = "<#> " + userAuth.getInternalToken() +
//                    " is your Self sign-in OTP. Don't share it with anyone. " +
//                    (appCode != null ? appCode : "");
//
//            // Initialize Twilio
//            Twilio.init(accountSid, authToken);
//
//            // Send SMS
//            Message message = Message.creator(
//                    new com.twilio.type.PhoneNumber(userAuth.getMobile()),
//                    new com.twilio.type.PhoneNumber(twilioPhoneNumber),
//                    msg
//            ).create();
//            userAuth.setStatus(PENDING.name());
//            // Log Twilio response
//            log.info("Twilio Message SID: {}", message.getSid());
//
//            // Prepare success response
//            responseDto.setStatus("Success");
//            responseDto.setMessage("OTP sent successfully");
//            responseDto.setProviderMessageId(message.getSid());
//        } catch (Exception e) {
//            log.error("Error sending SMS via Twilio: ", e);
//
//            // Prepare error response
//            responseDto.setStatus("Failed");
//            responseDto.setMessage("Failed to send OTP: " + e.getMessage());
//        }
//        userAuthDao.save(userAuth);
        return null;
    }

}
