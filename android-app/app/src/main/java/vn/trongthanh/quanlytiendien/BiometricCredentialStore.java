package vn.trongthanh.quanlytiendien;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

final class BiometricCredentialStore {
    private static final String KEY_ALIAS = "quanlytiendien_biometric_login";
    private static final String PREFS_NAME = "biometric_login";
    private static final String PREF_IV = "iv";
    private static final String PREF_CIPHERTEXT = "ciphertext";

    private final SharedPreferences preferences;

    BiometricCredentialStore(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    boolean hasCredentials() {
        return preferences.contains(PREF_IV) && preferences.contains(PREF_CIPHERTEXT);
    }

    Cipher createEncryptionCipher() throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
        return cipher;
    }

    Cipher createDecryptionCipher() throws Exception {
        String encodedIv = preferences.getString(PREF_IV, null);
        if (encodedIv == null || !hasCredentials()) {
            throw new IllegalStateException("No saved biometric login");
        }
        byte[] iv = Base64.decode(encodedIv, Base64.NO_WRAP);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(128, iv));
        return cipher;
    }

    void save(Cipher authenticatedCipher, String credentials) throws Exception {
        byte[] encrypted = authenticatedCipher.doFinal(credentials.getBytes(StandardCharsets.UTF_8));
        boolean saved = preferences.edit()
                .putString(PREF_IV, Base64.encodeToString(authenticatedCipher.getIV(), Base64.NO_WRAP))
                .putString(PREF_CIPHERTEXT, Base64.encodeToString(encrypted, Base64.NO_WRAP))
                .commit();
        if (!saved) throw new IllegalStateException("Could not store biometric login");
    }

    String decrypt(Cipher authenticatedCipher) throws Exception {
        String encoded = preferences.getString(PREF_CIPHERTEXT, null);
        if (encoded == null) throw new IllegalStateException("No saved biometric login");
        byte[] decrypted = authenticatedCipher.doFinal(Base64.decode(encoded, Base64.NO_WRAP));
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    void clear() {
        preferences.edit().clear().commit();
        try {
            KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
            keyStore.load(null);
            if (keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS);
        } catch (Exception ignored) {
        }
    }

    private SecretKey getOrCreateKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        if (keyStore.containsAlias(KEY_ALIAS)) {
            return (SecretKey) keyStore.getKey(KEY_ALIAS, null);
        }

        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setUserAuthenticationRequired(true)
                .setUserAuthenticationValidityDurationSeconds(-1)
                .setInvalidatedByBiometricEnrollment(true)
                .build();
        generator.init(spec);
        return generator.generateKey();
    }
}