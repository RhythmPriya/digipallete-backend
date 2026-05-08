package com.digipallete.models;

import java.sql.Timestamp;

public class Purchase {
    private int id;
    private int artworkId;
    private int buyerId;
    private int sellerId;
    private double purchasePrice;
    private String paymentMethod;
    private String transactionId;
    private String status; // pending, completed, cancelled
    private Timestamp purchaseDate;

    // Constructors
    public Purchase() {}

    public Purchase(int artworkId, int buyerId, int sellerId, 
                    double purchasePrice, String paymentMethod) {
        this.artworkId = artworkId;
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.purchasePrice = purchasePrice;
        this.paymentMethod = paymentMethod;
        this.status = "pending";
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getArtworkId() { return artworkId; }
    public void setArtworkId(int artworkId) { this.artworkId = artworkId; }

    public int getBuyerId() { return buyerId; }
    public void setBuyerId(int buyerId) { this.buyerId = buyerId; }

    public int getSellerId() { return sellerId; }
    public void setSellerId(int sellerId) { this.sellerId = sellerId; }

    public double getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(double purchasePrice) { this.purchasePrice = purchasePrice; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(Timestamp purchaseDate) { this.purchaseDate = purchaseDate; }
}