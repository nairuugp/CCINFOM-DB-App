package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SaleTransaction {
    private int transactionId, customerId, itemId;
    private LocalDate saleDate;
    private LocalDate paymentDate;
    private BigDecimal totalAmount;
    private String paymentStatus;
    private String paymentMethod;

    public SaleTransaction() {
    }

    public SaleTransaction(int transactionId, int customerId, int itemId, LocalDate saleDate,
                           LocalDate paymentDate, BigDecimal totalAmount, String paymentStatus, String paymentMethod) {
        this.transactionId = transactionId;
        this.customerId = customerId;
        this.itemId = itemId;
        this.saleDate = saleDate;
        this.paymentDate = paymentDate;
        this.totalAmount = totalAmount;
        this.paymentStatus = paymentStatus;
        this.paymentMethod = paymentMethod;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public LocalDate getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(LocalDate saleDate) {
        this.saleDate = saleDate;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public static String[] headers() {
        return new String[]{"ID", "Customer", "Item", "Sale Date", "Payment Date", "Total", "Status", "Method"};
    }

    public String[] toRow() {
        return new String[]{String.valueOf(transactionId), String.valueOf(customerId), String.valueOf(itemId),
                String.valueOf(saleDate), paymentDate == null ? "-" : paymentDate.toString(),
                String.valueOf(totalAmount), paymentStatus, paymentMethod};
    }
}
