package com.ssmbank.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 密码工具：SHA-256 + 固定盐值
 * 说明：生产环境建议替换为 BCrypt / Argon2 等自适应哈希算法
 */
public final class PasswordUtil {

    /** 盐值，必须与数据库初始化脚本中的摘要保持一致 */
    private static final String SALT = "SSM_BANK_2024";

    private PasswordUtil() {
    }

    /**
     * 生成密码摘要
     */
    public static String encrypt(String plainPassword) {
        if (plainPassword == null) {
            plainPassword = "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((plainPassword + SALT).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前 JDK 不支持 SHA-256", e);
        }
    }

    /**
     * 校验密码
     */
    public static boolean matches(String plainPassword, String encryptedPassword) {
        if (encryptedPassword == null) {
            return false;
        }
        return encrypt(plainPassword).equalsIgnoreCase(encryptedPassword);
    }
}
