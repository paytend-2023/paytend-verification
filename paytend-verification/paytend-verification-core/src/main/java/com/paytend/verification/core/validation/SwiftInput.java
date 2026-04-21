package com.paytend.verification.core.validation;

/**
 * BIC/SWIFT validation input.
 * Local replacement for com.paytend.common.validation.entity.Swift.SwiftInput.
 */
public class SwiftInput {
    private String identifierType;
    private String identifierValue;

    private SwiftInput() {}

    public String getIdentifierType()  { return identifierType; }
    public String getIdentifierValue() { return identifierValue; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String identifierType;
        private String identifierValue;
        public Builder identifierType(String t)  { this.identifierType = t; return this; }
        public Builder identifierValue(String v) { this.identifierValue = v; return this; }
        public SwiftInput build() {
            SwiftInput si = new SwiftInput();
            si.identifierType = this.identifierType;
            si.identifierValue = this.identifierValue;
            return si;
        }
    }
}
