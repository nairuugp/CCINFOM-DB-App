package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ClothingItem {
    private int itemId, sellerId, categoryId;
    private String itemName, itemDescription, size, condition;
    private BigDecimal price;
    private String itemStatus;          // Available / Reserved / Sold
    private LocalDate dateListed;

    public ClothingItem() {
    }

    public ClothingItem(int itemId, int sellerId, int categoryId, String itemName, String itemDescription,
                        String size, String condition, BigDecimal price, String itemStatus, LocalDate dateListed) {
        this.itemId = itemId;
        this.sellerId = sellerId;
        this.categoryId = categoryId;
        this.itemName = itemName;
        this.itemDescription = itemDescription;
        this.size = size;
        this.condition = condition;
        this.price = price;
        this.itemStatus = itemStatus;
        this.dateListed = dateListed;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getSellerId() {
        return sellerId;
    }

    public void setSellerId(int sellerId) {
        this.sellerId = sellerId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getItemDescription() {
        return itemDescription;
    }

    public void setItemDescription(String itemDescription) {
        this.itemDescription = itemDescription;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getItemStatus() {
        return itemStatus;
    }

    public void setItemStatus(String itemStatus) {
        this.itemStatus = itemStatus;
    }

    public LocalDate getDateListed() {
        return dateListed;
    }

    public void setDateListed(LocalDate dateListed) {
        this.dateListed = dateListed;
    }

    public static String[] headers() {
        return new String[]{"ID", "Seller", "Category", "Name", "Size", "Condition", "Price", "Status", "Listed"};
    }

    public String[] toRow() {
        return new String[]{String.valueOf(itemId), String.valueOf(sellerId), String.valueOf(categoryId),
                itemName, size, condition, String.valueOf(price), itemStatus, String.valueOf(dateListed)};
    }
}