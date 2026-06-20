package com.wallet.domain.exception;

/**
 * Raised when a transfer targets the same account as source and destination.
 */
public class SameAccountTransferException extends RuntimeException {

    public SameAccountTransferException() {
        super("Source and destination accounts must be different");
    }
}
