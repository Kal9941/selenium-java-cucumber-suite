package io.github.kal9941.saucedemo.pages.testpages;

import io.github.kal9941.saucedemo.data.Factories.WebFormData;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/** {@code web-form.html}: one field of every kind, submitted with GET. */
public class WebFormPage extends TestPage {

    private static final By TEXT = By.name("my-text");
    private static final By PASSWORD = By.name("my-password");
    private static final By TEXTAREA = By.name("my-textarea");
    private static final By DISABLED = By.name("my-disabled");
    private static final By READ_ONLY = By.name("my-readonly");
    private static final By SELECT = By.name("my-select");
    private static final By DATALIST = By.name("my-datalist");
    private static final By FILE = By.name("my-file");
    private static final By SECOND_CHECKBOX = By.id("my-check-2");
    private static final By FIRST_RADIO = By.id("my-radio-1");
    private static final By SECOND_RADIO = By.id("my-radio-2");
    private static final By COLOR = By.name("my-colors");
    private static final By DATE = By.name("my-date");
    private static final By RANGE = By.name("my-range");
    /** The only button of the form, without id or name: documented {@code [R-SEL]} exception. */
    private static final By SUBMIT = By.cssSelector("button[type=\"submit\"]");
    private static final By RECEIVED = By.id("message");

    public WebFormPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "/web-form.html";
    }

    public void fill(WebFormData data) {
        type(TEXT, data.text());
        type(PASSWORD, data.password());
        type(TEXTAREA, data.lines());
        new Select(visible(SELECT)).selectByVisibleText(data.option().label());
        type(DATALIST, data.city());
        click(SECOND_CHECKBOX);
        click(SECOND_RADIO);
        // Firefox ignores keys on a color field (its picker belongs to the system): the value is set by script.
        ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", visible(COLOR), data.color());
        type(DATE, data.date());
        visible(DATE).sendKeys(Keys.TAB); // closes the calendar, which would cover the button
        visible(RANGE).sendKeys(Keys.HOME);
        for (int step = 0; step < data.level(); step++) {
            visible(RANGE).sendKeys(Keys.ARROW_RIGHT);
        }
    }

    /** Whether the second radio button took the selection from the first: both are submitted with the same value. */
    public boolean onlyTheSecondRadioIsSelected() {
        return visible(SECOND_RADIO).isSelected() && !visible(FIRST_RADIO).isSelected();
    }

    public void submit() {
        click(SUBMIT);
        wait.until(ExpectedConditions.urlContains("submitted-form.html"));
    }

    public String confirmation() {
        return text(RECEIVED);
    }

    /** The submitted fields, by name, as the browser sent them in the address. */
    public Map<String, List<String>> received() {
        return Arrays.stream(URI.create(currentUrl()).getRawQuery().split("&"))
                .map(pair -> pair.split("=", 2))
                .collect(Collectors.groupingBy(pair -> pair[0], Collectors.mapping(
                        pair -> URLDecoder.decode(pair[1], StandardCharsets.UTF_8).replace("\r\n", "\n"), Collectors.toList())));
    }

    /** What the three text fields hold: the editable one, the disabled one and the read-only one. */
    public record TextFields(String editable, String disabled, String readOnly) {
    }

    /** Clicks each text field and types, as a person would. */
    public void typeInEveryTextField(String text) {
        for (By field : List.of(TEXT, DISABLED, READ_ONLY)) {
            WebElement input = visible(field);
            new Actions(driver).click(input).sendKeys(text).perform();
        }
    }

    public TextFields textFields() {
        return new TextFields(value(TEXT), value(DISABLED), value(READ_ONLY));
    }

    private String value(By by) {
        return visible(by).getDomProperty("value");
    }

    public void chooseFile(Path file) {
        visible(FILE).sendKeys(file.toString());
    }

    public String chosenFileName() {
        return (String) ((JavascriptExecutor) driver).executeScript("return arguments[0].files[0].name;", visible(FILE));
    }

    /** The content the page itself reads from the chosen file. */
    public String chosenFileContent() {
        return (String) ((JavascriptExecutor) driver).executeAsyncScript(
                "const done = arguments[arguments.length - 1]; arguments[0].files[0].text().then(done);", visible(FILE));
    }
}
