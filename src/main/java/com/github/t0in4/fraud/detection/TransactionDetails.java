package com.github.t0in4.fraud.detection;

public record TransactionDetails(String txId, float distanceFromLastTransaction, float ratioToMedianPrice, boolean usedChip,
                                 boolean usedPinNumber, boolean onlineOrder) {}