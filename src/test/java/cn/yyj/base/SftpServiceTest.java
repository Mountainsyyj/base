package cn.yyj.base;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SftpServiceTest {

    private static final String SFTP_USER = "testuser";
    private static final String SFTP_PASS = "testpass";

    static GenericContainer<?> sftpContainer = new GenericContainer<>(
            DockerImageName.parse("atmoz/sftp"))
            .withExposedPorts(22)
            .withCommand(SFTP_USER + ":" + SFTP_PASS + ":::upload");

    SftpService sftpService;

    @BeforeAll
    static void beforeAll() {
        sftpContainer.start();
    }

    @AfterAll
    static void afterAll() {
        sftpContainer.stop();
    }

    @BeforeEach
    void setUp() {
        sftpService = new SftpService();
        sftpService.connect(
                sftpContainer.getHost(),
                sftpContainer.getMappedPort(22),
                SFTP_USER,
                SFTP_PASS
        );
    }

    @AfterEach
    void tearDown() {
        sftpService.disconnect();
    }

    @Test
    void shouldUploadAndDownloadFile() {
        String remotePath = "upload/test.txt";
        byte[] content = "Hello, SFTP!".getBytes(StandardCharsets.UTF_8);

        sftpService.uploadFile(remotePath, content);
        byte[] downloaded = sftpService.downloadFile(remotePath);

        assertEquals("Hello, SFTP!", new String(downloaded, StandardCharsets.UTF_8));
    }

    @Test
    void shouldListFiles() {
        sftpService.uploadFile("upload/file1.txt", "content1".getBytes(StandardCharsets.UTF_8));
        sftpService.uploadFile("upload/file2.txt", "content2".getBytes(StandardCharsets.UTF_8));
        sftpService.uploadFile("upload/file3.txt", "content3".getBytes(StandardCharsets.UTF_8));

        List<String> files = sftpService.listFiles("upload");

        long txtCount = files.stream()
                .filter(f -> f.endsWith(".txt"))
                .count();
        assertTrue(txtCount >= 3);
    }

    @Test
    void shouldDeleteFile() {
        String remotePath = "upload/to_delete.txt";
        sftpService.uploadFile(remotePath, "delete me".getBytes(StandardCharsets.UTF_8));

        sftpService.deleteFile(remotePath);

        List<String> files = sftpService.listFiles("upload");
        boolean exists = files.stream()
                .anyMatch(f -> f.contains("to_delete.txt"));
        assertFalse(exists);
    }
}
