package util;

import java.util.regex.Pattern;

public interface emailValidation {

    String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@" + "(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";

    Pattern pattern = Pattern.compile(emailRegex);


    static boolean checkMail(String email){
        if (email != null) {
            return pattern.matcher(email).matches();
        }
        return false;
    }

}
