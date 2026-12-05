package example.config;

import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;

public enum Browser {
    CHROME, FIREFOX; //, EDGE;

    MutableCapabilities options() {
        return switch (this) {
            case CHROME  -> new ChromeOptions();
            case FIREFOX -> new FirefoxOptions();
            //case EDGE    -> new EdgeOptions();
        };
    }
}