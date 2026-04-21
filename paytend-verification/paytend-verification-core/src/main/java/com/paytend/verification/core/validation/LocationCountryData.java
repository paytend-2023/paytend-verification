package com.paytend.verification.core.validation;

/**
 * IP-to-country lookup result.
 * Local replacement for com.paytend.common.parameter.model.LocationCountryData.
 */
public class LocationCountryData {
    private String ip;
    private String isoCode;

    public LocationCountryData() {}

    public LocationCountryData(String ip, String isoCode) {
        this.ip = ip;
        this.isoCode = isoCode;
    }

    public String getIp()      { return ip; }
    public String getIsoCode() { return isoCode; }

    public void setIp(String ip)          { this.ip = ip; }
    public void setIsoCode(String isoCode){ this.isoCode = isoCode; }
}
