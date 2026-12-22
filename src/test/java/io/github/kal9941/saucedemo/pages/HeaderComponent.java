package io.github.kal9941.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebDriver;

/** Shared app header (cart badge, cart link and side menu), present on every authenticated page. */
public class HeaderComponent extends UiComponent {

    public static final By CART_LINK = testId("shopping-cart-link");
    public static final By CART_BADGE = testId("shopping-cart-badge");
    public static final By LOGOUT_LINK = testId("logout-sidebar-link");
    public static final By RESET_APP_STATE_LINK = testId("reset-sidebar-link");
    /** The burger button has no data-test attribute: documented {@code [R-SEL]} exception. */
    public static final By MENU_BUTTON = By.id("react-burger-menu-btn");
    /** Third-party container without data-test or id: documented {@code [R-SEL]} exception. */
    private static final By MENU_CONTAINER = By.cssSelector(".bm-menu-wrap");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    public void openCart() {
        click(CART_LINK);
    }

    public String cartBadgeText() {
        return text(CART_BADGE);
    }

    public boolean cartBadgeIsGone() {
        return isGone(CART_BADGE);
    }

    /**
     * Opens the side menu once the menu library has settled.
     *
     * <p>Measured app race (react-burger-menu, {@code .agents/AGENTS.md} §4.1): after page load the
     * library applies {@code hidden} to the closed menu 70–600 ms later. A click inside that window
     * opens the menu and the late {@code hidden} then hides it, so Logout never shows. Waiting for
     * the settled closed state is a state wait, not a fixed sleep.
     */
    public void openMenu() {
        wait.until(d -> d.findElement(MENU_CONTAINER).getDomAttribute("hidden") != null);
        click(MENU_BUTTON);
        visible(LOGOUT_LINK);
    }

    public void logout() {
        openMenu();
        chooseLogout();
    }

    /** Clicks Logout in the side menu that is already open. */
    public void chooseLogout() {
        click(LOGOUT_LINK);
    }

    public Rectangle menuRect() {
        return visible(MENU_CONTAINER).getRect();
    }

    /** Width available to the page, without the scroll bar. */
    public int pageWidth() {
        return ((Number) ((JavascriptExecutor) driver).executeScript("return document.documentElement.clientWidth;")).intValue();
    }

    public Rectangle cartLinkRect() {
        return visible(CART_LINK).getRect();
    }

    public Rectangle menuButtonRect() {
        return visible(MENU_BUTTON).getRect();
    }
}
