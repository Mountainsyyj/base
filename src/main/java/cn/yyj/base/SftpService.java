package cn.yyj.base;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class SftpService {

    private Session session;
    private ChannelSftp channel;

    public void connect(String host, int port, String username, String password) {
        try {
            JSch jsch = new JSch();
            session = jsch.getSession(username, host, port);
            session.setPassword(password);
            session.setConfig("StrictHostKeyChecking", "no");
            session.connect();

            channel = (ChannelSftp) session.openChannel("sftp");
            channel.connect();
        } catch (Exception e) {
            throw new RuntimeException("Failed to connect to SFTP server", e);
        }
    }

    public void uploadFile(String remotePath, byte[] content) {
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(content)) {
            channel.put(inputStream, remotePath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload file: " + remotePath, e);
        }
    }

    public byte[] downloadFile(String remotePath) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            channel.get(remotePath, outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to download file: " + remotePath, e);
        }
    }

    public List<String> listFiles(String remotePath) {
        try {
            Vector<?> entries = channel.ls(remotePath);
            List<String> names = new ArrayList<>();
            for (Object entry : entries) {
                ChannelSftp.LsEntry lsEntry = (ChannelSftp.LsEntry) entry;
                String name = lsEntry.getFilename();
                if (!".".equals(name) && !"..".equals(name)) {
                    names.add(name);
                }
            }
            return names;
        } catch (Exception e) {
            throw new RuntimeException("Failed to list files: " + remotePath, e);
        }
    }

    public void deleteFile(String remotePath) {
        try {
            channel.rm(remotePath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete file: " + remotePath, e);
        }
    }

    public void disconnect() {
        if (channel != null) {
            channel.disconnect();
        }
        if (session != null) {
            session.disconnect();
        }
    }
}
