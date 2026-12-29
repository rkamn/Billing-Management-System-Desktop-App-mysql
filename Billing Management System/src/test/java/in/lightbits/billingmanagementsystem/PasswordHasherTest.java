package in.lightbits.billingmanagementsystem;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {
    @Test
    void hashesAndVerifiesPasswordsWithoutStoringTheOriginalValue() throws Exception {
        String password = "test-password";
        String hash = PasswordHasher.hash(password);

        assertNotEquals(password, hash);
        assertTrue(PasswordHasher.verify(password, hash));
        assertFalse(PasswordHasher.verify("incorrect-password", hash));
    }

    @Test
    void verifiesLegacyPlaintextPasswordsForLoginUpgrade() throws Exception {
        assertTrue(PasswordHasher.verify("legacy-password", "legacy-password"));
        assertFalse(PasswordHasher.verify("incorrect-password", "legacy-password"));
    }
}
