package tn.isim.autocare.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

import tn.isim.autocare.util.AuthValidator;
import tn.isim.autocare.util.PasswordHasher;


public class AuthRepository {
    public enum Result { SUCCESS, EMAIL_TAKEN, BAD_CREDENTIALS }

    private static final String FILE = "autocare_accounts";
    private static final String SESSION = "session_email";
    private static final String NAME = "name:";
    private static final String SALT = "salt:";
    private static final String HASH = "hash:";

    private final SharedPreferences store;

    public AuthRepository(Context context) {
        store = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public Result signUp(String name, String email, String password) {
        String key = AuthValidator.normalizeEmail(email);
        if (store.contains(HASH + key)) return Result.EMAIL_TAKEN;
        String salt = PasswordHasher.newSalt();
        store.edit()
                .putString(NAME + key, name.trim())
                .putString(SALT + key, salt)
                .putString(HASH + key, PasswordHasher.hash(password, salt))
                .putString(SESSION, key)
                .apply();
        return Result.SUCCESS;
    }

    public Result login(String email, String password) {
        String key = AuthValidator.normalizeEmail(email);
        String salt = store.getString(SALT + key, null);
        String hash = store.getString(HASH + key, null);
        if (salt == null || hash == null || !PasswordHasher.matches(password, salt, hash)) {
            return Result.BAD_CREDENTIALS;
        }
        store.edit().putString(SESSION, key).apply();
        return Result.SUCCESS;
    }

    public boolean isLoggedIn() {
        String email = store.getString(SESSION, null);
        return email != null && store.contains(HASH + email);
    }

    public String currentEmail() {
        return store.getString(SESSION, "");
    }

    public String currentName() {
        return store.getString(NAME + currentEmail(), "");
    }


    public void logout() {
        store.edit().remove(SESSION).apply();
    }
}
