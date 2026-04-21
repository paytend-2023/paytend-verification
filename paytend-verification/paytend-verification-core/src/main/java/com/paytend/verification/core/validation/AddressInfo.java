package com.paytend.verification.core.validation;

/**
 * Address validation result.
 * Local replacement for com.paytend.common.validation.entity.address.AddressInfo.
 */
public class AddressInfo {
    private final String formattedAddress;
    private final double latitude;
    private final double longitude;

    public AddressInfo(String formattedAddress, double latitude, double longitude) {
        this.formattedAddress = formattedAddress;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getFormattedAddress() { return formattedAddress; }
    public double getLatitude()         { return latitude; }
    public double getLongitude()        { return longitude; }
}
