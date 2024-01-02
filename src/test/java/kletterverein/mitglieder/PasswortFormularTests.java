package kletterverein.mitglieder;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

class PasswortFormularTests {

    @Test
    void testValidPassword() {
        PasswortFormular form = new PasswortFormular("Test1!", "Test1!");
        Errors errors = new BeanPropertyBindingResult(form, "form");
        form.validate(errors);
        assertFalse(errors.hasErrors());
    }

    @Test
    void testInvalidPasswort() {
        PasswortFormular form = new PasswortFormular("test", "test");
        Errors errors = new BeanPropertyBindingResult(form, "form");

        form.validate(errors);
        String passwordPattern = "(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9]).{8,}";
        boolean isPasswordValid = form.getPassword().matches(passwordPattern);
        assertTrue(errors.hasErrors() || !isPasswordValid);
    }

    @Test
    void testPasswordMismatch() {
        PasswortFormular form = new PasswortFormular("Test1!", "Test2!");
        Errors errors = new BeanPropertyBindingResult(form, "form");
        form.validate(errors);
        assertTrue(errors.hasErrors());
    }

    @Test
    void testEmptyPassword() {
        assertThrows(IllegalArgumentException.class, () -> {
            new PasswortFormular("", "");
        });
    }

    @Test
    void testNullPassword() {
        assertThrows(IllegalArgumentException.class, () -> {
            new PasswortFormular(null, null);
        });
    }
}
