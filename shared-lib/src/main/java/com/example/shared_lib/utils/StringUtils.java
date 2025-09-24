package com.example.shared_lib.utils;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class StringUtils {

    private static final SecureRandom secureRandom = new SecureRandom();

    public static String generateKeyword(int n) {
        String alphaNumericString = "ABCDEFGHIJKLMNOPQRSTUVWXYZ" + "abcdefghijklmnopqrstuwxyz" + "0123456789";
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            int index = (int) (alphaNumericString.length() * Math.random());
            sb.append(alphaNumericString.charAt(index));
        }
        return sb.toString();
    }

    public static String generateOTP() {
        int otp = 1000 + secureRandom.nextInt(9000); // Generates a 4-digit OTP between 1000 and 9999
        return String.valueOf(otp);
    }
}