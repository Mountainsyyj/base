package cn.yyj.base;

import org.apache.commons.net.ftp.FTPClient;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class FtpService {

    private final FTPClient ftpClient;

    public FtpService() {
        this.ftpClient = new FTPClient();
    }

    public void connect(String host, int port, String username, String password) {
        try {
            ftpClient.connect(host, port);
            ftpClient.login(username, password);
            ftpClient.enterLocalPassiveMode();
            ftpClient.setFileType(FTPClient.BINARY_FILE_TYPE);
        } catch (IOException e) {
            throw new RuntimeException("Failed to connect to FTP server", e);
        }
    }

    public void uploadFile(String remotePath, byte[] content) {
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(content)) {
            boolean success = ftpClient.storeFile(remotePath, inputStream);
            if (!success) {
                throw new RuntimeException("Failed to upload file: " + remotePath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file: " + remotePath, e);
        }
    }

    public byte[] downloadFile(String remotePath) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            boolean success = ftpClient.retrieveFile(remotePath, outputStream);
            if (!success) {
                throw new RuntimeException("Failed to download file: " + remotePath);
            }
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to download file: " + remotePath, e);
        }
    }

    public String[] listFiles(String remotePath) {
        try {
            String[] names = ftpClient.listNames(remotePath);
            return names != null ? names : new String[0];
        } catch (IOException e) {
            throw new RuntimeException("Failed to list files: " + remotePath, e);
        }
    }

    public boolean deleteFile(String remotePath) {
        try {
            return ftpClient.deleteFile(remotePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file: " + remotePath, e);
        }
    }

    public void disconnect() {
        try {
            if (ftpClient.isConnected()) {
                ftpClient.logout();
                ftpClient.disconnect();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to disconnect from FTP server", e);
        }
    }
}
