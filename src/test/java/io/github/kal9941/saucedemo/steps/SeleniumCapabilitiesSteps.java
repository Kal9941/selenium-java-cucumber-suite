package io.github.kal9941.saucedemo.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.kal9941.saucedemo.context.UiSession;
import io.github.kal9941.saucedemo.data.Factories;
import io.github.kal9941.saucedemo.data.Factories.WebFormData;
import io.github.kal9941.saucedemo.data.TestFiles;
import io.github.kal9941.saucedemo.driver.VirtualPasskeys;
import io.github.kal9941.saucedemo.pages.testpages.DownloadsPage;
import io.github.kal9941.saucedemo.pages.testpages.FramePage;
import io.github.kal9941.saucedemo.pages.testpages.MousePage;
import io.github.kal9941.saucedemo.pages.testpages.PasskeyPage;
import io.github.kal9941.saucedemo.pages.testpages.PasskeyPage.Registration;
import io.github.kal9941.saucedemo.pages.testpages.ShadowRootPage;
import io.github.kal9941.saucedemo.pages.testpages.WebFormPage;
import io.github.kal9941.saucedemo.pages.testpages.WebFormPage.TextFields;
import io.github.kal9941.saucedemo.support.Eventually;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/** Steps on the test pages of the Selenium project, for what SauceDemo does not have. */
public class SeleniumCapabilitiesSteps {

    private static final Duration DOWNLOAD_BUDGET = Duration.ofSeconds(15);

    private final UiSession ui;
    private WebFormData form;
    private TextFields before;
    private String typed;
    private Path upload;
    private VirtualPasskeys passkeys;
    private Registration registration;

    public SeleniumCapabilitiesSteps(UiSession ui) {
        this.ui = ui;
    }

    private WebFormPage webForm() {
        return new WebFormPage(ui.driver());
    }

    private ShadowRootPage shadowRoot() {
        return new ShadowRootPage(ui.driver());
    }

    private FramePage frame() {
        return new FramePage(ui.driver());
    }

    private MousePage mouse() {
        return new MousePage(ui.driver());
    }

    private PasskeyPage passkeyPage() {
        return new PasskeyPage(ui.driver());
    }

    @Given("I am on the web form")
    public void iAmOnTheWebForm() {
        webForm().open();
    }

    @When("I fill every kind of field")
    public void iFillEveryKindOfField() {
        form = Factories.webFormData();
        webForm().fill(form);
        assertThat(webForm().onlyTheSecondRadioIsSelected()).as("the second radio button replaced the first").isTrue();
    }

    @When("I submit the web form")
    public void iSubmitTheWebForm() {
        webForm().submit();
    }

    @Then("the form was received with the values I chose")
    public void theFormWasReceivedWithTheValuesIChose() {
        assertThat(webForm().confirmation()).isEqualTo("Received!");
        assertThat(webForm().received())
                .containsEntry("my-text", List.of(form.text()))
                .containsEntry("my-password", List.of(form.password()))
                .containsEntry("my-textarea", List.of(form.lines()))
                .containsEntry("my-select", List.of(form.option().value()))
                .containsEntry("my-datalist", List.of(form.city()))
                .containsEntry("my-check", List.of("on", "on")) // one was already ticked, the other by the scenario
                .containsEntry("my-colors", List.of(form.color()))
                .containsEntry("my-date", List.of(form.date()))
                .containsEntry("my-range", List.of(String.valueOf(form.level())))
                .doesNotContainKey("my-disabled");
    }

    @When("I type in the editable, the disabled and the read-only field")
    public void iTypeInTheTextFields() {
        before = webForm().textFields();
        typed = Factories.webFormData().text();
        webForm().typeInEveryTextField(typed);
    }

    @Then("only the editable field changes")
    public void onlyTheEditableFieldChanges() {
        assertThat(webForm().textFields()).isEqualTo(new TextFields(typed, before.disabled(), before.readOnly()));
    }

    @Given("I am on the shadow root page")
    public void iAmOnTheShadowRootPage() {
        shadowRoot().open();
    }

    @Given("an ordinary search does not find the checkbox")
    public void anOrdinarySearchDoesNotFindTheCheckbox() {
        assertThat(shadowRoot().checkboxesInTheDocument()).as("checkboxes found from the document").isZero();
        assertThat(shadowRoot().isTicked()).as("checkbox ticked at the start").isFalse();
    }

    @When("I tick the checkbox inside the shadow root")
    public void iTickTheCheckboxInsideTheShadowRoot() {
        shadowRoot().tick();
    }

    @Then("the checkbox is ticked")
    public void theCheckboxIsTicked() {
        assertThat(shadowRoot().isTicked()).as("checkbox ticked").isTrue();
    }

    @Given("I am on the page with a frame")
    public void iAmOnThePageWithAFrame() {
        frame().open();
    }

    @When("I submit the form inside the frame")
    public void iSubmitTheFormInsideTheFrame() {
        frame().submitTheFormInTheFrame();
    }

    @Then("only the frame shows {string}")
    public void onlyTheFrameShows(String result) {
        assertThat(frame().resultInTheFrame()).isEqualTo(result);
        assertThat(frame().heading()).as("heading of the page around the frame").isEqualTo("This is the heading");
        assertThat(frame().showsTheResultOutsideTheFrame()).as("result outside the frame").isFalse();
        assertThat(frame().isStillOpen()).as("the page with the frame is still open").isTrue();
    }

    @Given("I am on the mouse page")
    public void iAmOnTheMousePage() {
        mouse().open();
    }

    @Given("the box is away from its target")
    public void theBoxIsAwayFromItsTarget() {
        assertThat(mouse().theBoxOverlapsTheTarget()).as("box over its target at the start").isFalse();
        assertThat(mouse().dropStatus()).as("drop reported at the start").isEmpty();
    }

    @When("I drag the box to its target")
    public void iDragTheBoxToItsTarget() {
        mouse().dragTheBoxToTheTarget();
    }

    @Then("the page reports the drop")
    public void thePageReportsTheDrop() {
        Eventually.assertThat(() -> mouse().dropStatus(), status -> assertThat(status).as("drop status").isEqualTo("dropped"));
    }

    @Then("the box is over its target")
    public void theBoxIsOverItsTarget() {
        assertThat(mouse().theBoxOverlapsTheTarget()).as("box over its target").isTrue();
    }

    @When("I right-click the field")
    public void iRightClickTheField() {
        mouse().rightClickTheField();
    }

    @When("I double-click the field")
    public void iDoubleClickTheField() {
        mouse().closeTheContextMenu();
        mouse().doubleClickTheField();
    }

    @Then("the page reports {string}")
    public void thePageReports(String gesture) {
        Eventually.assertThat(() -> mouse().clickStatus(), status -> assertThat(status).as("gesture seen by the page").isEqualTo(gesture));
    }

    @When("I choose a text file to upload")
    public void iChooseATextFileToUpload() throws IOException {
        upload = Files.createTempFile("saucedemo-upload-", ".txt");
        Files.writeString(upload, Factories.webFormData().lines());
        webForm().chooseFile(upload);
    }

    @Then("the page reads the name and the content of that file")
    public void thePageReadsTheNameAndTheContentOfThatFile() throws IOException {
        assertThat(webForm().chosenFileName()).isEqualTo(upload.getFileName().toString());
        assertThat(webForm().chosenFileContent()).isEqualTo(Files.readString(upload));
    }

    @Given("I am on the downloads page")
    public void iAmOnTheDownloadsPage() {
        new DownloadsPage(ui.driver()).open();
    }

    @When("I download every file")
    public void iDownloadEveryFile() {
        ui.downloads();
        new DownloadsPage(ui.driver()).downloadEveryFile();
    }

    @Then("these files are downloaded, identical to the ones on the server:")
    public void theseFilesAreDownloaded(List<String> names) {
        Eventually.assertThat(() -> ui.downloads().names(),
                found -> assertThat(found).as("downloaded files").containsExactlyInAnyOrderElementsOf(names), DOWNLOAD_BUDGET);
        for (String name : names) {
            byte[] original = TestFiles.onTheServer(name);
            Eventually.assertThat(() -> ui.downloads().content(name),
                    content -> assertThat(content).as("content of %s", name).isEqualTo(original), DOWNLOAD_BUDGET);
        }
    }

    @Given("the browser has a virtual authenticator")
    public void theBrowserHasAVirtualAuthenticator() {
        passkeys = new VirtualPasskeys(ui.rawDriver());
    }

    @Given("I am on the passkey page")
    public void iAmOnThePasskeyPage() {
        passkeyPage().open();
    }

    @When("I register a passkey")
    public void iRegisterAPasskey() {
        registration = passkeyPage().register();
        assertThat(registration.status()).as("answer to the registration").isEqualTo("OK");
    }

    @Then("the authenticator holds one passkey for the site")
    public void theAuthenticatorHoldsOnePasskeyForTheSite() {
        assertThat(passkeys.sites()).as("sites with a passkey").containsExactly(passkeyPage().site());
    }

    @Then("the site accepts a login with that passkey")
    public void theSiteAcceptsALoginWithThatPasskey() {
        assertThat(passkeyPage().logIn(registration.id())).as("answer to the login").isEqualTo("OK");
    }

    @After
    public void deleteTheUploadedFile() throws IOException {
        if (upload != null) {
            Files.deleteIfExists(upload);
        }
    }
}
