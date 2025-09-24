package com.example.userservice.service.auth;


import com.example.userservice.enums.auth.AuthProvider;
import com.example.userservice.process.auth.AbstractProcessAuth;
import com.example.userservice.process.auth.EmailProcess;
import com.example.userservice.process.auth.GoogleProcess;
import com.example.userservice.process.auth.SMSProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ProcessorFactory {

    private final GoogleProcess googleProcessor;

    private final EmailProcess emailProcess;
    private final SMSProcess smsProcessor;

    public ProcessorFactory(GoogleProcess googleProcessor, EmailProcess emailProcess, SMSProcess smsProcessor) {
        this.googleProcessor = googleProcessor;
        this.emailProcess = emailProcess;
        this.smsProcessor = smsProcessor;
    }


    public AbstractProcessAuth getProcessor(AuthProvider authProvider) {
        switch (authProvider) {
            case GOOGLE:
                return googleProcessor;
            case EMAIL:
                return emailProcess;
            case SMS:
                return smsProcessor;
            default:
                log.error("Failed to return auth processor object while processing for channel: {}", authProvider);
                return null;
        }
    }
}
