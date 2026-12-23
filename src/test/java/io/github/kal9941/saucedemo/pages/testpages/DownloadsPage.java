package io.github.kal9941.saucedemo.pages.testpages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** {@code downloads/download.html}: three files to download. */
public class DownloadsPage extends TestPage {

    private static final List<By> LINKS = List.of(By.id("file-1"), By.id("file-2"), By.id("file-3"));

    public DownloadsPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "/downloads/download.html";
    }

    public void downloadEveryFile() {
        LINKS.forEach(this::click);
    }
}
