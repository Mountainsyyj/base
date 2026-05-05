import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

public class StandardTest {
    @BeforeAll
    static void beforeAll() {
        System.out.println("Before all tests");
    }

    @BeforeEach
    void beforeEach() {
        System.out.println("Before each test");
    }

    @Test
    void successfulTest() {
        System.out.println("This test should pass");
    }

    @Test
    void failingTest() {
        System.out.println("This test should fail");
        Assertions.fail("a failing test");
    }

    @Test
    void abortedTest() {
        System.out.println("abortedTest");
        Assertions.assertTrue("abc".contains("Z"));
        Assertions.fail("test should have been aborted");
    }

    @Test
    @Disabled("for demonstration purposes")
    void disabledTest() {
        System.out.println("This test should be skipped");
    }


    @AfterEach
    void afterEach() {
        System.out.println("After each test");
    }

    @AfterAll
    static void afterAll() {
        System.out.println("After all tests");
    }



}
