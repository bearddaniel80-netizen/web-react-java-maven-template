package example.controller;

import example.config.Browser;
import example.config.Properties;
import example.component.DriverFactory;

import java.time.Duration;
import java.util.function.Consumer;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
abstract class BaseTest {

    @Autowired
    protected Properties props;

    @Autowired
    private DriverFactory driverFactory;

    /** Opens a fresh session on the given browser and always quits it. */
    protected void run(Browser browser, Consumer<WebDriver> test) {
        WebDriver driver = driverFactory.create(browser);
        try {
            test.accept(driver);
        } finally {
            driver.quit();   // leaked sessions block Grid slots
        }
    }

    protected WebDriverWait waitFor(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }
}