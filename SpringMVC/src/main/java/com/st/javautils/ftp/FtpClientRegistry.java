package com.st.javautils.ftp;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.yaml.snakeyaml.Yaml;

/**
 * Loads FTP configuration from a YAML file and exposes ready-to-use clients keyed by code.
 */
public class FtpClientRegistry {
    private final Map<String, FtpClientSettings> settingsByCode;

    /**
     * Reads ftp.yml from the classpath.
     */
    public FtpClientRegistry() {
        this("ftp.yml");
    }

    /**
     * @return immutable view of configured FTP endpoints keyed by code.
     */
    public Map<String, FtpClientSettings> getSettingsByCode() {
        return java.util.Collections.unmodifiableMap(settingsByCode);
    }

    /**
     * @param yamlLocation classpath location or absolute file path to the yaml.
     */
    public FtpClientRegistry(String yamlLocation) {
        this.settingsByCode = loadSettings(yamlLocation);
    }

    /**
     * Builds a connected {@link FTPClient} based on the supplied code.
     * The caller is responsible for closing the returned client.
     */
    public FTPClient createClient(String code) throws IOException {
        FtpClientSettings settings = settingsByCode.get(code);
        if (settings == null) {
            throw new IllegalArgumentException("Unknown FTP client code: " + code);
        }

        FTPClient client = new FTPClient();
        client.setConnectTimeout(settings.getConnectTimeoutMs());
        client.setControlEncoding(settings.getControlEncoding());

        client.connect(settings.getHost(), settings.getPort());
        int replyCode = client.getReplyCode();
        if (!FTPReply.isPositiveCompletion(replyCode)) {
            client.disconnect();
            throw new IOException("FTP server refused connection for code " + code + ": " + replyCode);
        }

        boolean loggedIn = client.login(settings.getUsername(), settings.getPassword());
        if (!loggedIn) {
            client.logout();
            client.disconnect();
            throw new IOException("Unable to login to FTP server for code " + code);
        }

        if (settings.isPassiveMode()) {
            client.enterLocalPassiveMode();
        }
        client.setFileType(FTP.BINARY_FILE_TYPE);
        return client;
    }

    private Map<String, FtpClientSettings> loadSettings(String yamlLocation) {
        FtpSettings ftpSettings = parseYaml(yamlLocation);
        Map<String, FtpClientSettings> map = new HashMap<String, FtpClientSettings>();
        for (FtpClientSettings clientSettings : ftpSettings.getClients()) {
            if (clientSettings.getCode() == null || clientSettings.getCode().trim().isEmpty()) {
                continue;
            }
            map.put(clientSettings.getCode(), clientSettings);
        }
        return map;
    }

    private FtpSettings parseYaml(String yamlLocation) {
        InputStream inputStream = null;
        try {
            inputStream = locateInputStream(yamlLocation);
            Yaml yaml = new Yaml();
            FtpSettings settings = yaml.loadAs(inputStream, FtpSettings.class);
            if (settings == null) {
                return new FtpSettings();
            }
            return settings;
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException ignored) {
                    // ignore close exception
                }
            }
        }
    }

    private InputStream locateInputStream(String yamlLocation) {
        InputStream stream = Thread.currentThread().getContextClassLoader().getResourceAsStream(yamlLocation);
        if (stream != null) {
            return stream;
        }
        try {
            return new FileInputStream(yamlLocation);
        } catch (IOException e) {
            throw new IllegalArgumentException("Unable to locate YAML configuration: " + yamlLocation, e);
        }
    }
}
