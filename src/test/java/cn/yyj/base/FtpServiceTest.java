package cn.yyj.base;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.utility.DockerImageName;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FtpServiceTest {

    private static final String FTP_USER = "testuser";
    private static final String FTP_PASS = "testpass";

    static GenericContainer<?> ftpContainer = new GenericContainer<>(
            DockerImageName.parse("fauria/vsftpd"))
            .withNetworkMode("host")
            .withEnv("FTP_USER", FTP_USER)
            .withEnv("FTP_PASS", FTP_PASS)
            .withEnv("PASV_ADDRESS", "127.0.0.1")
            .withEnv("PASV_MIN_PORT", "21100")
            .withEnv("PASV_MAX_PORT", "21104");

    FtpService ftpService;

    @BeforeAll
    static void beforeAll() {
        ftpContainer.start();
    }

    @AfterAll
    static void afterAll() {
        ftpContainer.stop();
    }

    @BeforeEach
    void setUp() {
        ftpService = new FtpService();
        ftpService.connect(
                ftpContainer.getHost(),
                21,
                FTP_USER,
                FTP_PASS
        );
    }

    @AfterEach
    void tearDown() {
        ftpService.disconnect();
    }

    @Test
    void shouldUploadAndDownloadFile() {
        String remotePath = "/test.txt";
        byte[] content = "Hello, FTP!".getBytes(StandardCharsets.UTF_8);

        ftpService.uploadFile(remotePath, content);
        byte[] downloaded = ftpService.downloadFile(remotePath);

        assertEquals("Hello, FTP!", new String(downloaded, StandardCharsets.UTF_8));
    }

    @Test
    void shouldListFiles() {
        ftpService.uploadFile("/file1.txt", "content1".getBytes(StandardCharsets.UTF_8));
        ftpService.uploadFile("/file2.txt", "content2".getBytes(StandardCharsets.UTF_8));
        ftpService.uploadFile("/file3.txt", "content3".getBytes(StandardCharsets.UTF_8));

        String[] files = ftpService.listFiles("/");

        long txtCount = Arrays.stream(files)
                .filter(f -> f.endsWith(".txt"))
                .count();
        assertTrue(txtCount >= 3);
    }

    @Test
    void shouldDeleteFile() {
        String remotePath = "/to_delete.txt";
        ftpService.uploadFile(remotePath, "delete me".getBytes(StandardCharsets.UTF_8));

        boolean deleted = ftpService.deleteFile(remotePath);

        assertTrue(deleted);
        String[] files = ftpService.listFiles("/");
        boolean exists = Arrays.stream(files)
                .anyMatch(f -> f.contains("to_delete.txt"));
        assertFalse(exists);
    }
}
