package com.st.javautils.ftp;

import java.io.IOException;
import java.util.Map;

import org.apache.commons.net.ftp.FTPClient;

/**
 * Simple bootstrap class demonstrating how to obtain FTP clients by code.
 */
public final class FtpApplication {
    private FtpApplication() {
    }

    public static void main(String[] args) throws IOException {
        FtpClientRegistry registry = new FtpClientRegistry();
        Map<String, FtpClientSettings> available = registry.getSettingsByCode();
        System.out.println("Configured FTP codes: " + available.keySet());

        if (!available.isEmpty()) {
            String firstCode = available.keySet().iterator().next();
            FTPClient client = registry.createClient(firstCode);
            try {
                System.out.println("Connected to FTP server for code: " + firstCode);
            } finally {
                if (client.isConnected()) {
                    client.logout();
                    client.disconnect();
                }
            }
        }
    }
}
