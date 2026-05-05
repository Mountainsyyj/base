import cn.yyj.base.DemoDao;
import cn.yyj.base.DemoService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

public class HelloWorldTest {

    @Test
    void firstTest() {
        Assertions.assertEquals(2, 1 + 1);
    }
    
    @Test
    void mockTest() {
        DemoDao demoDao = Mockito.mock(DemoDao.class);
        Mockito.when(demoDao.getDemoStatus()).thenReturn(1);
        Assertions.assertEquals(1, demoDao.getDemoStatus());


        DemoService demoService = new DemoService(demoDao);
        Assertions.assertEquals(1, demoService.getDemoStatus());
    }

}
