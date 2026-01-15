package com.jalin.transform_atmc.util;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPInputStream;

public class GzipDecoder {

    public static String decompressFromGzBase64(String compressedBase64) {
        if (compressedBase64 == null || compressedBase64.isEmpty()) {
            return null;
        }

        byte[] compressedBytes = Base64.getDecoder().decode(compressedBase64);

        try (ByteArrayInputStream byteStream = new ByteArrayInputStream(compressedBytes);
             GZIPInputStream gzipStream = new GZIPInputStream(byteStream);
             InputStreamReader reader = new InputStreamReader(gzipStream, StandardCharsets.UTF_8);
             BufferedReader bufferedReader = new BufferedReader(reader)) {

            StringBuilder output = new StringBuilder();
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                output.append(line);
            }
            return output.toString();

        } catch (IOException e) {
            throw new RuntimeException("Failed to GZIP decompress", e);
        }
    }
}

