public abstract class user {
    protected String userID;
    protected String name;
    protected String email;
    protected String nationalID;  
    protected String passwordHash;  

    public user(String userID, String name, String email,
                String nationalID, String passwordHash) {
        this.userID       = userID;
        this.name         = name;
        this.email        = email;
        this.nationalID   = nationalID;
        this.passwordHash = passwordHash;
    }

    // Abstract: each role has different menu/dashboard
    public abstract void showDashboard();

    public String getUserID() { return userID; }
    public String getName()   { return name; }
    public String getEmail()  { return email; }
    public String getNationalID() { return nationalID; }
    public String getPasswordHash() { return passwordHash; }
}
