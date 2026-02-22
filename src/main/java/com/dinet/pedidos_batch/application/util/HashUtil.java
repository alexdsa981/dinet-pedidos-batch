package com.dinet.pedidos_batch.application.util;

import java.security.MessageDigest;
import java.util.HexFormat;

public class HashUtil {
    public static String calcularSha256(byte[] archivoBytes) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(archivoBytes);
        return HexFormat.of().formatHex(hash);
    }
}