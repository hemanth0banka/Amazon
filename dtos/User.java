package dtos;

import java.util.ArrayList;
import java.util.List;

public class User{
    private String id;
    private String name;
    private String email;
    private String phone;
    List<Address> addresses;
    User(String id,String name,String email,String phone){
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        addresses = new ArrayList<>();
    }

    public void addAddress(Address address) {
        addresses.add(address);
    }

    public Address getAddress(String addressId) {
        for(Address address : addresses) if(address.getId().equals(addressId)) return address;
        throw new RuntimeException("Address not found");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }
}