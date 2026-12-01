package model;

public class Category {
    private int categoryId;
    private String categoryName;
    private String categoryDescription;

    public Category() {
    }

    public Category(int categoryId, String categoryName, String categoryDescription) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.categoryDescription = categoryDescription;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryDescription() {
        return categoryDescription;
    }

    public void setCategoryDescription(String categoryDescription) {
        this.categoryDescription = categoryDescription;
    }

    public static String[] headers() {
        return new String[]{"ID", "Name", "Description"};
    }
    public String[] toRow() {
        return new String[]{String.valueOf(categoryId), categoryName, categoryDescription == null ? "" : categoryDescription};
    }
}