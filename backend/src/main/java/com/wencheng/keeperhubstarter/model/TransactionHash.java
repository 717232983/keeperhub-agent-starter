package com.wencheng.keeperhubstarter.model;

public record TransactionHash(
        String hash,
        String nodeId,
        String chainId,
        Integer loopIndex
) {
}
