package com.st.javautils.ftp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Wrapper for all FTP client settings loaded from YAML.
 */
public class FtpSettings {
    private List<FtpClientSettings> clients = new ArrayList<FtpClientSettings>();

    public List<FtpClientSettings> getClients() {
        return Collections.unmodifiableList(clients);
    }

    public void setClients(List<FtpClientSettings> clients) {
        if (clients == null) {
            this.clients = new ArrayList<FtpClientSettings>();
        } else {
            this.clients = new ArrayList<FtpClientSettings>(clients);
        }
    }
}
