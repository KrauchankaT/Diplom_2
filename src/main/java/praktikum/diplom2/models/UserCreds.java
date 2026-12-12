package praktikum.diplom2.models;

public class UserCreds {

    private String email;
    private String password;

    private UserCreds(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public static UserCreds credsFromUser(User user) {
        return new UserCreds(user.getEmail(), user.getPassword());
    }

    public static UserCreds creds(String email, String password) {
        return new UserCreds(email, password);
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
