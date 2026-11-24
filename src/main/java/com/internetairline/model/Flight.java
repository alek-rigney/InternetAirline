package com.internetairline.model;

import java.text.DecimalFormat;

public class Flight {
    private int fid;
    private int fnumber;
    private String fdate;
    private String ftime;
    private double price;
    private int flightClass;
    private int capacity;
    private int available;
    private int orig;
    private int dest;

    private City origCity;
    private City destCity;

    public Flight() {
    }

    public Flight(int fid, int fnumber, String fdate, String ftime, double price, int flightClass,
            int capacity, int available, int orig, int dest) {
        this.fid = fid;
        this.fnumber = fnumber;
        this.fdate = fdate;
        this.ftime = ftime;
        this.price = price;
        this.flightClass = flightClass;
        this.capacity = capacity;
        this.available = available;
        this.orig = orig;
        this.dest = dest;
    }

    public int getFid() {
        return fid;
    }

    public void setFid(int fid) {
        this.fid = fid;
    }

    public int getFnumber() {
        return fnumber;
    }

    public void setFnumber(int fnumber) {
        this.fnumber = fnumber;
    }

    public String getFdate() {
        return fdate;
    }

    public void setFdate(String fdate) {
        this.fdate = fdate;
    }

    public String getFtime() {
        return ftime;
    }

    public void setFtime(String ftime) {
        this.ftime = ftime;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getFlightClass() {
        return flightClass;
    }

    public void setFlightClass(int flightClass) {
        this.flightClass = flightClass;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getAvailable() {
        return available;
    }

    public void setAvailable(int available) {
        this.available = available;
    }

    public int getOrig() {
        return orig;
    }

    public void setOrig(int orig) {
        this.orig = orig;
    }

    public int getDest() {
        return dest;
    }

    public void setDest(int dest) {
        this.dest = dest;
    }

    public City getOrigCity() {
        return origCity;
    }

    public void setOrigCity(City origCity) {
        this.origCity = origCity;
    }

    public City getDestCity() {
        return destCity;
    }

    public void setDestCity(City destCity) {
        this.destCity = destCity;
    }

    public String getClassName() {
        switch (flightClass) {
            case 1:
                return "First Class";
            case 2:
                return "Business Class";
            case 3:
            default:
                return "Economy Class";
        }
    }

    public String getFormattedPrice() {
        return new DecimalFormat("$#,##0.00").format(price);
    }
}
