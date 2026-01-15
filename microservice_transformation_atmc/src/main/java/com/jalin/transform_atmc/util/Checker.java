package com.jalin.transform_atmc.util;

public class Checker {

    public static boolean isOnUs(String acquirer, String issuer) {
        return acquirer != null && acquirer.equals(issuer);
    }

    public static boolean isHimbara(String issuer) {
        // contoh: cek kode himbara BRI, BNI, BTN, Mandiri
        return "002".equals(issuer) || "008".equals(issuer) || "009".equals(issuer) || "200".equals(issuer);
    }

    public static boolean isValidAcquirer(String acquirer) {
        return acquirer != null && !acquirer.isEmpty();
    }

    public static boolean isValidIssuer(String issuer) {
        return issuer != null && !issuer.isEmpty();
    }
}