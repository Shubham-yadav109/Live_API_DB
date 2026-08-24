package com.example.demo.service;

import com.example.demo.dto.RegisterRequest;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final TwoFactorService twoFactorService;

    /*
     * Stores only the 2Factor session ID.
     *
     * It does NOT store the actual OTP.
     */
    private final Map<String, String> otpSessionStorage =
            new ConcurrentHashMap<>();

    public AuthService(
            UserRepository userRepository,
            TwoFactorService twoFactorService) {

        this.userRepository = userRepository;
        this.twoFactorService = twoFactorService;
    }

    public Map<String, Object> checkMobile(
            String mobileNumber) {

        Map<String, Object> response = new java.util.HashMap<>();

        try {

            boolean exists =
                    userRepository.existsByMobileNumber(
                            mobileNumber
                    );

            /*
             * 2Factor generates and sends the real OTP.
             */
            String sessionId =
                    twoFactorService.sendOtp(mobileNumber);

            /*
             * Store only the session ID.
             */
            otpSessionStorage.put(
                    mobileNumber,
                    sessionId
            );

            response.put("success", true);
            response.put("isRegistered", exists);
            response.put(
                    "message",
                    "OTP sent successfully"
            );

        } catch (Exception e) {

            response.put("success", false);
            response.put(
                    "message",
                    "Failed to send OTP"
            );

            System.out.println(
                    "OTP Error: " + e.getMessage()
            );
        }

        return response;
    }

    public Map<String, Object> verifyOtp(
            String mobileNumber,
            String otp) {

        Map<String, Object> response =
                new java.util.HashMap<>();

        /*
         * Get 2Factor session ID.
         */
        String sessionId =
                otpSessionStorage.get(mobileNumber);

        if (sessionId == null) {

            response.put("success", false);
            response.put(
                    "message",
                    "OTP session not found or expired"
            );

            return response;
        }

        try {

            /*
             * Ask 2Factor to verify the OTP.
             */
            boolean verified =
                    twoFactorService.verifyOtp(
                            sessionId,
                            otp
                    );

            if (!verified) {

                response.put("success", false);
                response.put(
                        "message",
                        "Invalid OTP"
                );

                return response;
            }

            /*
             * OTP successfully verified.
             */
            otpSessionStorage.remove(
                    mobileNumber
            );

            response.put("success", true);
            response.put(
                    "message",
                    "OTP verified successfully"
            );

        } catch (Exception e) {

            response.put("success", false);
            response.put(
                    "message",
                    "OTP verification failed"
            );

            System.out.println(
                    "OTP Verify Error: "
                            + e.getMessage()
            );
        }

        return response;
    }

    public Map<String, Object> register(
            RegisterRequest request) {

        Map<String, Object> response =
                new java.util.HashMap<>();

        if (userRepository.existsByMobileNumber(
                request.getMobileNumber())) {

            response.put("success", false);
            response.put(
                    "message",
                    "Mobile number already registered"
            );

            return response;
        }

        User user = new User(
                request.getMobileNumber(),
                request.getName()
        );

        User savedUser =
                userRepository.save(user);

        response.put("success", true);
        response.put(
                "message",
                "Registration successful"
        );

        response.put(
                "userId",
                savedUser.getId()
        );

        return response;
    }
}