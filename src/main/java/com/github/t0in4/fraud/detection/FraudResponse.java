package com.github.t0in4.fraud.detection;

public record FraudResponse(String txId, boolean fraud) {
}
