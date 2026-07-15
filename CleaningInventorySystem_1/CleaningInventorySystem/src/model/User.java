package model;

public class User extends BaseEntity {
    private String username;
    private String passwordHash;
    private String salt;
    private String email;
    private String fullName;
    private Role role;
    private boolean active = true;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isSupervisor() { return role == Role.SUPERVISOR; }

    @Override
    public String toString() {
        return fullName + " (" + username + ") - " + role;
    }
}
