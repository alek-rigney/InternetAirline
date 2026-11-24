package com.internetairline.model;

import java.text.DecimalFormat;

public class Reservation {
    private int ordernum;
    private int cid;
    private int departureFlightId;
    private Integer returnFlightId;
    private int quantity;
    private String cardNum;
    private int cardMonth;
    private int cardYear;
    private String orderDate;

    private Flight departureFlight;
    private Flight returnFlight;
    private Customer customer;
    private double totalPrice;

    public Reservation() {
    }

    public Reservation(int ordernum, int cid, int departureFlightId, Integer returnFlightId,
            int quantity, String cardNum, int cardMonth, int cardYear, String orderDate) {
        this.ordernum = ordernum;
        this.cid = cid;
        this.departureFlightId = departureFlightId;
        this.returnFlightId = returnFlightId;
        this.quantity = quantity;
        this.cardNum = cardNum;
        this.cardMonth = cardMonth;
        this.cardYear = cardYear;
        this.orderDate = orderDate;
    }

    public int getOrdernum() {
        return ordernum;
    }

    public void setOrdernum(int ordernum) {
        this.ordernum = ordernum;
    }

    public int getCid() {
        return cid;
    }

    public void setCid(int cid) {
        this.cid = cid;
    }

    public int getDepartureFlightId() {
        return departureFlightId;
    }

    public void setDepartureFlightId(int departureFlightId) {
        this.departureFlightId = departureFlightId;
    }

    public Integer getReturnFlightId() {
        return returnFlightId;
    }

    public void setReturnFlightId(Integer returnFlightId) {
        this.returnFlightId = returnFlightId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getCardNum() {
        return cardNum;
    }

    public void setCardNum(String cardNum) {
        this.cardNum = cardNum;
    }

    public int getCardMonth() {
        return cardMonth;
    }

    public void setCardMonth(int cardMonth) {
        this.cardMonth = cardMonth;
    }

    public int getCardYear() {
        return cardYear;
    }

    public void setCardYear(int cardYear) {
        this.cardYear = cardYear;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public Flight getDepartureFlight() {
        return departureFlight;
    }

    public void setDepartureFlight(Flight departureFlight) {
        this.departureFlight = departureFlight;
    }

    public Flight getReturnFlight() {
        return returnFlight;
    }

    public void setReturnFlight(Flight returnFlight) {
        this.returnFlight = returnFlight;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public boolean isRoundTrip() {
        return returnFlightId != null && returnFlightId > 0;
    }

    public String getFormattedTotalPrice() {
        return new DecimalFormat("$#,##0.00").format(totalPrice);
    }

    public String getMaskedCardNumber() {
        if (cardNum == null || cardNum.length() < 4) {
            return "****";
        }
        String digitsOnly = cardNum.replaceAll("\\s+", "");
        if (digitsOnly.length() <= 4) {
            return "**** " + digitsOnly;
        }
        String last4 = digitsOnly.substring(digitsOnly.length() - 4);
        return "**** **** **** " + last4;
    }
}
