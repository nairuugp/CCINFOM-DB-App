package model;

public class Seller {
    private int sellerId;
    private String firstName, lastName, emailAddress, street, city, province, postalCode, contactNumber;

    public Seller() {
    }

    public Seller(int sellerId, String firstName, String lastName, String emailAddress,
                  String street, String city, String province, String postalCode, String contactNumber) {
        this.sellerId = sellerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.emailAddress = emailAddress;
        this.street = street;
        this.city = city;
        this.province = province;
        this.postalCode = postalCode;
        this.contactNumber = contactNumber;
    }

    public int getSellerId() {
        return sellerId;
    }

    public void setSellerId(int sellerId) {
        this.sellerId = sellerId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public static String[] headers() {
        return new String[]{"ID", "First Name", "Last Name", "Email", "Street", "City", "Province", "Postal", "Contact"};
    }

    public String[] toRow() {
        return new String[]{String.valueOf(sellerId), firstName, lastName, emailAddress, street, city,
                province, postalCode, contactNumber};
    }
}