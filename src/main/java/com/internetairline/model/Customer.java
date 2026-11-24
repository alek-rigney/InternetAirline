package com.internetairline.model;

public class Customer {
    private int cid;
    private String name;
    private String email;
    private String address;
    private String password;

    public Customer() {
    }

    public Customer(int cid, String name, String email, String address, String password) {
        this.cid = cid;
        this.name = name;
        this.email = email;
        this.address = address;
        this.password = password;
    }

    public int getCid() {
        return cid;
    }

    public void setCid(int cid) {
        this.cid = cid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCname() {
        return name;
    }

    public void setCname(String cname) {
        this.name = cname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
