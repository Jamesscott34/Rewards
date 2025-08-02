/**
 * Security Utilities for Children's Rewards App
 * 
 * This class provides security-related utilities for password hashing and verification.
 * It implements SHA-256 hashing with optional salt generation for enhanced security.
 * 
 * The class provides both simple hashing and salted hashing methods to accommodate
 * different security requirements. All methods are static for easy access.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class for password security operations.
 * Provides methods for hashing passwords and verifying them against stored hashes.
 */
public class SecurityUtils {
    
    // ==================== CONSTANTS ====================
    /** Android KeyStore provider name for secure key storage */
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    /** Alias for the app's encryption key in the KeyStore */
    private static final String KEY_ALIAS = "RewardsAppKey";
    /** AES encryption transformation with GCM mode and no padding */
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";

    // ==================== PASSWORD HASHING METHODS ====================
    
    /**
     * Hashes a password using SHA-256 algorithm.
     * This method provides basic password hashing without salt.
     * 
     * @param password The plain text password to hash
     * @return Base64 encoded hash of the password
     * @throws RuntimeException if SHA-256 algorithm is not available
     */
    public static String hashPassword(String password) {
        try {
            // Create SHA-256 message digest instance
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            // Generate hash from password bytes
            byte[] hash = digest.digest(password.getBytes());
            // Encode hash as Base64 string for storage
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    /**
     * Verifies a password against a stored hash.
     * 
     * @param password The plain text password to verify
     * @param hashedPassword The stored hash to compare against
     * @return true if the password matches the hash, false otherwise
     */
    public static boolean verifyPassword(String password, String hashedPassword) {
        String hashedInput = hashPassword(password);
        return hashedInput.equals(hashedPassword);
    }

    /**
     * Generates a cryptographically secure random salt.
     * The salt is 16 bytes (128 bits) long and encoded as Base64.
     * 
     * @return Base64 encoded salt string
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Hashes a password with a salt using SHA-256 algorithm.
     * This method provides enhanced security by combining the password with a salt.
     * 
     * @param password The plain text password to hash
     * @param salt The salt to combine with the password
     * @return Base64 encoded hash of the salted password
     * @throws RuntimeException if SHA-256 algorithm is not available
     */
    public static String hashPasswordWithSalt(String password, String salt) {
        try {
            // Create SHA-256 message digest instance
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            // Update digest with salt bytes
            digest.update(salt.getBytes());
            // Generate hash from password bytes
            byte[] hash = digest.digest(password.getBytes());
            // Encode hash as Base64 string for storage
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    /**
     * Verifies a password against a stored hash using salt.
     * 
     * @param password The plain text password to verify
     * @param salt The salt used when creating the hash
     * @param hashedPassword The stored hash to compare against
     * @return true if the password matches the hash, false otherwise
     */
    public static boolean verifyPasswordWithSalt(String password, String salt, String hashedPassword) {
        String hashedInput = hashPasswordWithSalt(password, salt);
        return hashedInput.equals(hashedPassword);
    }
} 