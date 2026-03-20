package com.rasmusthingholm.cobol_banking_bridge.cobol;

public enum CobolBinary {
    TRANSACTION_ENGINE("transaction-engine"),
    INTEREST_CALC("interest-calc"),
    ACCOUNT_STATEMENT("account-statement");

    private final String binaryName;

    CobolBinary(String binaryName) {
        this.binaryName = binaryName;
    }

    public String getBinaryName() { return binaryName; }
}