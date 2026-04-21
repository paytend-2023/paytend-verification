package com.paytend.verification.core.validation;

/**
 * BIC/SWIFT bank details result.
 * Local replacement for com.paytend.common.validation.entity.Swift.SwiftInfo.
 */
public class SwiftInfo {
    private String bicSwift;
    private String bankName;
    private String bankBranch;
    private String bankAddress;
    private String bankCity;
    private String bankState;
    private String bankPostCode;
    private String bankCountry;
    private String bankCountryISO;
    private String currency;

    public String getBicSwift()      { return bicSwift; }
    public String getBankName()      { return bankName; }
    public String getBankBranch()    { return bankBranch; }
    public String getBankAddress()   { return bankAddress; }
    public String getBankCity()      { return bankCity; }
    public String getBankState()     { return bankState; }
    public String getBankPostCode()  { return bankPostCode; }
    public String getBankCountry()   { return bankCountry; }
    public String getBankCountryISO(){ return bankCountryISO; }
    public String getCurrency()      { return currency; }

    public void setBicSwift(String v)      { this.bicSwift = v; }
    public void setBankName(String v)      { this.bankName = v; }
    public void setBankBranch(String v)    { this.bankBranch = v; }
    public void setBankAddress(String v)   { this.bankAddress = v; }
    public void setBankCity(String v)      { this.bankCity = v; }
    public void setBankState(String v)     { this.bankState = v; }
    public void setBankPostCode(String v)  { this.bankPostCode = v; }
    public void setBankCountry(String v)   { this.bankCountry = v; }
    public void setBankCountryISO(String v){ this.bankCountryISO = v; }
    public void setCurrency(String v)      { this.currency = v; }
}
