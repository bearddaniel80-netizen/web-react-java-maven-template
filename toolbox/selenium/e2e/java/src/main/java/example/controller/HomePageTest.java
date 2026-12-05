package example.controller;

import example.config.Browser;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

class HomePageTest extends BaseTest {

    @ParameterizedTest(name = "{0}")
    @EnumSource(Browser.class)   // add names = "EDGE", mode = EXCLUDE on ARM
    void homePageLoads(Browser browser) {
        run(browser, driver -> {
            driver.get(props.baseUrl());

            waitFor(driver).until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("#root")));

            assertThat(driver.getTitle()).isNotBlank();
        });
    }
}