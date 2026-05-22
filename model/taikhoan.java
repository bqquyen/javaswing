package model;

public class taikhoan {
    private String email;
    private byte[] passwordHash;
    private byte[] salt; 
    private String role;
    private Integer maGV;
    private String maHS;

    public taikhoan() {
    }

    public taikhoan(String email, byte[] passwordHash, byte[] salt, String role, Integer maGV, String maHS) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.role = role;
        this.maGV = maGV;
        this.maHS = maHS;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public byte[] getPasswordHash() { return passwordHash; }
    public void setPasswordHash(byte[] passwordHash) { this.passwordHash = passwordHash; }

    public byte[] getSalt() { return salt; }
    public void setSalt(byte[] salt) { this.salt = salt; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Integer getMaGV() { return maGV; }
    public void setMaGV(Integer maGV) { this.maGV = maGV; }

    public String getMaHS() { return maHS; }
    public void setMaHS(String maHS) { this.maHS = maHS; }
}