package example.component;

import example.config.Browser;
import example.config.Properties;

import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.net.URI;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.springframework.stereotype.Component;

@Component
public class DriverFactory {

    private final Properties props;

    public DriverFactory(Properties props) {
        this.props = props;
    }

    public WebDriver create(Browser browser) {
        try {
            return new RemoteWebDriver(URI.create(props.seleniumUrl()).toURL(), browser.options());
        } catch (MalformedURLException e) {
            throw new UncheckedIOException(e);
        }
    }
}