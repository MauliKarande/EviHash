package com.evihash.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class PasswordConstraintValidator implements ConstraintValidator<ValidPassword, String> {
    
    // Password must be at least 8 characters
    private static final int MIN_LENGTH = 8;
    
    // Password must be at most 128 characters
    private static final int MAX_LENGTH = 128;
    
    // At least one uppercase letter
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile(".*[A-Z].*");
    
    // At least one lowercase letter
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile(".*[a-z].*");
    
    // At least one digit
    private static final Pattern DIGIT_PATTERN = Pattern.compile(".*[0-9].*");
    
    // At least one special character
    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*");
    
    @Override
    public void initialize(ValidPassword constraintAnnotation) {
    }
    
    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        
        List<String> errors = new ArrayList<>();
        
        if (password.length() < MIN_LENGTH) {
            errors.add("Password must be at least " + MIN_LENGTH + " characters long");
        }
        
        if (password.length() > MAX_LENGTH) {
            errors.add("Password must be at most " + MAX_LENGTH + " characters long");
        }
        
        if (!UPPERCASE_PATTERN.matcher(password).matches()) {
            errors.add("Password must contain at least one uppercase letter (A-Z)");
        }
        
        if (!LOWERCASE_PATTERN.matcher(password).matches()) {
            errors.add("Password must contain at least one lowercase letter (a-z)");
        }
        
        if (!DIGIT_PATTERN.matcher(password).matches()) {
            errors.add("Password must contain at least one digit (0-9)");
        }
        
        if (!SPECIAL_CHAR_PATTERN.matcher(password).matches()) {
            errors.add("Password must contain at least one special character (!@#$%^&*()_+-=[]{}|;':\",./<>?)");
        }
        
        if (!errors.isEmpty()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(String.join(". ", errors))
                   .addConstraintViolation();
            return false;
        }
        
        return true;
    }
    
    /**
     * Static method to validate password and return list of errors
     */
    public static List<String> validatePassword(String password) {
        List<String> errors = new ArrayList<>();
        
        if (password == null || password.isEmpty()) {
            errors.add("Password is required");
            return errors;
        }
        
        if (password.length() < MIN_LENGTH) {
            errors.add("At least " + MIN_LENGTH + " characters");
        }
        
        if (!UPPERCASE_PATTERN.matcher(password).matches()) {
            errors.add("One uppercase letter (A-Z)");
        }
        
        if (!LOWERCASE_PATTERN.matcher(password).matches()) {
            errors.add("One lowercase letter (a-z)");
        }
        
        if (!DIGIT_PATTERN.matcher(password).matches()) {
            errors.add("One digit (0-9)");
        }
        
        if (!SPECIAL_CHAR_PATTERN.matcher(password).matches()) {
            errors.add("One special character (!@#$%^&*)");
        }
        
        return errors;
    }
    
    /**
     * Check if password is valid
     */
    public static boolean isPasswordValid(String password) {
        return validatePassword(password).isEmpty();
    }
}
