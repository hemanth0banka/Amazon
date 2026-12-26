package dtos;

public class Address {
    private String id;
    private String street;
    private String city;
    private String state;
    private String pincode;

    public Address(String id, String street, String city, String state, String pincode) {
        this.id = id;
        this.street = street;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
    }

    public String getId() {
        return id;
    }

    public String toString() {
        return street + ", " + city + ", " + state + " - " + pincode;
    }
}