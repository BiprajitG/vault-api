package com.vault.app.structures;

public class Account {

    private final int id;
    private final int org_id;
    private String username;
    private String password;
    private String note;

    public Account(int id, int org_id, String username, String password, String note) {
        this.id = id;
        this.org_id = org_id;
        this.username = username;
        this.password = password;
        this.note = note;
    }

    public int getId() {
        return id;
    }

    public int getOrgId() {
        return org_id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
