package models;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BillingInfo {
    private String firstName;
    private String lastName;
    private String country;
    private String streetAddress;
    private String city;
    //    private String state;
    private String zipCode;
    private String phoneNumber;
    private String email;
}
