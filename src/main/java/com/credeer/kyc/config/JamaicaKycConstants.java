package com.credeer.kyc.config;

import java.util.Arrays;
import java.util.List;

public class JamaicaKycConstants {
    
    public static final List<String> JAMAICA_PARISHES = Arrays.asList(
        "Kingston",
        "St. Andrew",
        "St. Catherine",
        "Clarendon",
        "Manchester",
        "St. Elizabeth",
        "Westmoreland",
        "Hanover",
        "St. James",
        "Trelawny",
        "St. Ann",
        "St. Mary",
        "Portland",
        "St. Thomas"
    );
    
    public static final String JAMAICA_PHONE_REGEX = "\\+1876\\d{7}|876\\d{7}|\\d{7}";
    public static final String TRN_REGEX = "\\d{9}";
    public static final String JAMAICA_COUNTRY_CODE = "Jamaica";
    
    private JamaicaKycConstants() {
        // Utility class
    }
    
    public static boolean isValidParish(String parish) {
        return JAMAICA_PARISHES.contains(parish);
    }
}