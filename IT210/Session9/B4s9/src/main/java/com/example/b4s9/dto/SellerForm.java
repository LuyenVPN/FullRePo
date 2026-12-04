package com.example.b4s9.dto;

public class SellerForm {
    private String name;
    private String email;
    private String shopName;
    private String address;


    public SellerForm() {
    }

    public SellerForm( String name, String email, String shopName,String address) {
        this.address = address;
        this.email = email;
        this.name = name;
        this.shopName = shopName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }
}

