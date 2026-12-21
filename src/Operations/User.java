package Operations;

public class User {

    private String userName;
    private String email;
    private String password;
    private String plan;

    User(String userName, String email, String password, String plan) {
        this.userName = userName;
        this.email = email;
        this.password = password;
        this.plan = plan;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getUserName() {
        return userName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPlan() {
        return plan;
    }

}
