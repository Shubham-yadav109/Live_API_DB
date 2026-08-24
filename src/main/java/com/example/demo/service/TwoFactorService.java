package com.example.demo.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Service
public class TwoFactorService {

    @Value("${twofactor.api-key}")
    private String apiKey;

    @Value("${twofactor.sender-id}")
    private String senderId;

    private final RestTemplate restTemplate;

    private final ObjectMapper objectMapper;

    public TwoFactorService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Send OTP using 2Factor.
     *
     * 2Factor generates the OTP and sends it to the mobile number.
     *
     * @param mobileNumber user's mobile number
     * @return 2Factor session ID
     */
    public String sendOtp(String mobileNumber) {

        String phoneNumber = normalizePhoneNumber(mobileNumber);

        String url = UriComponentsBuilder
                .fromUriString(
                        "https://2factor.in/API/V1/{apiKey}/SMS/{phone}/AUTOGEN"
                )
                .buildAndExpand(
                        apiKey,
                        phoneNumber
                )
                .encode()
                .toUriString();

        try {

            String response = restTemplate.getForObject(
                    url,
                    String.class
            );

            System.out.println(
                    "2Factor Send OTP Response: " + response
            );

            Map<String, Object> data =
                    objectMapper.readValue(
                            response,
                            new TypeReference<Map<String, Object>>() {}
                    );

            String status =
                    String.valueOf(data.get("Status"));

            if ("Success".equalsIgnoreCase(status)) {

                /*
                 * 2Factor returns the session ID
                 * in the Details field.
                 */
                return String.valueOf(
                        data.get("Details")
                );
            }

            throw new RuntimeException(
                    "2Factor OTP sending failed: "
                            + data.get("Details")
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to send OTP through 2Factor: "
                            + e.getMessage(),
                    e
            );
        }
    }

    /**
     * Verify OTP using the 2Factor session ID.
     *
     * @param sessionId session ID received when OTP was sent
     * @param otp OTP entered by the user
     * @return true if OTP is valid
     */
    public boolean verifyOtp(
            String sessionId,
            String otp) {

        String url = UriComponentsBuilder
                .fromUriString(
                        "https://2factor.in/API/V1/{apiKey}/SMS/VERIFY/{sessionId}/{otp}"
                )
                .buildAndExpand(
                        apiKey,
                        sessionId,
                        otp
                )
                .encode()
                .toUriString();

        try {

            String response = restTemplate.getForObject(
                    url,
                    String.class
            );

            System.out.println(
                    "2Factor Verify OTP Response: "
                            + response
            );

            Map<String, Object> data =
                    objectMapper.readValue(
                            response,
                            new TypeReference<Map<String, Object>>() {}
                    );

            String status =
                    String.valueOf(
                            data.get("Status")
                    );

            String details =
                    String.valueOf(
                            data.get("Details")
                    );

            return "Success".equalsIgnoreCase(status)
                    && "OTP Matched".equalsIgnoreCase(details);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to verify OTP through 2Factor: "
                            + e.getMessage(),
                    e
            );
        }
    }

    /**
     * Convert Indian mobile number into +91XXXXXXXXXX format.
     */
    private String normalizePhoneNumber(
            String mobileNumber) {

        if (mobileNumber == null ||
                mobileNumber.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Mobile number cannot be empty"
            );
        }

        String number =
                mobileNumber.trim();

        /*
         * +918779023384
         */
        if (number.startsWith("+91")) {

            if (number.length() != 13) {
                throw new IllegalArgumentException(
                        "Invalid Indian mobile number"
                );
            }

            return number;
        }

        /*
         * 918779023384
         */
        if (number.startsWith("91")
                && number.length() == 12) {

            return "+" + number;
        }

        /*
         * 8779023384
         */
        if (number.length() == 10) {

            return "+91" + number;
        }

        throw new IllegalArgumentException(
                "Invalid Indian mobile number"
        );
    }
}