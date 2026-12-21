package util;

import java.util.regex.Pattern;

public class passwordValidation {

    public static boolean validatePassword(String pass) {

        String passwordRegex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&+=])(?=.{8,}).*$";

        Pattern pattern = Pattern.compile(passwordRegex);

        return pattern.matcher(pass).matches();
    }
}
