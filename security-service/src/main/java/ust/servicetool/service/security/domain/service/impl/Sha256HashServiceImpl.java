package ust.servicetool.service.security.domain.service.impl;

import org.springframework.stereotype.Service;
import ust.servicetool.service.security.domain.service.HashService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class Sha256HashServiceImpl implements HashService {

    private static final String HASH_ALGORITHM = "SHA-256";

    @Override
    public String hash(String str) {
        if (str == null) {
            return null;
        }
        try {
            var bytes = MessageDigest.getInstance(HASH_ALGORITHM)
                    .digest(str.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm is not available", e);
        }
    }
}
