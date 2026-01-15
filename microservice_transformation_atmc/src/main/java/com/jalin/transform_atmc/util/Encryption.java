package com.jalin.transform_atmc.util;

import java.util.Base64;

public class Encryption {

    // dummy AES/Base64 – ganti dengan lib crypto sesuai kebutuhan PCI-DSS
    public static String encryptPan(String pan) {
        if (pan == null) return null;
        return Base64.getEncoder().encodeToString(pan.getBytes());
    }

    public static String decryptPan(String encrypted) {
        if (encrypted == null) return null;
        return new String(Base64.getDecoder().decode(encrypted));
    }
}