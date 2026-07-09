package com.wencheng.keeperhubstarter.core;

public class KeeperHubRemoteException extends RuntimeException {
    private final int statusCode;

    public KeeperHubRemoteException(int statusCode, String body) {
        super("KeeperHub API returned HTTP " + statusCode + ": " + body);
        this.statusCode = statusCode;
    }

    public int statusCode() {
        return statusCode;
    }
}
