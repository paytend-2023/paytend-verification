package com.paytend.verification.core.validation;

/**
 * Address validation input.
 * Local replacement for com.paytend.common.validation.entity.address.AddressInput.
 */
public class AddressInput {
    private String address;

    private AddressInput() {}

    public String getAddress() { return address; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String address;
        public Builder address(String address) { this.address = address; return this; }
        public AddressInput build() {
            AddressInput ai = new AddressInput();
            ai.address = this.address;
            return ai;
        }
    }
}
