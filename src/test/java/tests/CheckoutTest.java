package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Requirement R5: checkout with first name, last name and postal code. */
class CheckoutTest extends BaseTest {

    private static final By FINISH = dataTest("finish");

    @Test
    @DisplayName("TC-05 Checkout with valid data shows the thank-you message")
    void tc05_checkoutWithValidData() {
        loginAsValidUser();
        click(ADD_BACKPACK);
        visible(CART_BADGE);
        click(dataTest("shopping-cart-link"));
        click(dataTest("checkout"));

        type(dataTest("firstName"), "Ali");
        type(dataTest("lastName"), "Khan");
        type(dataTest("postalCode"), "44000");
        click(dataTest("continue"));

        // Either the overview page opens or the form shows an error.
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(FINISH),
                ExpectedConditions.visibilityOfElementLocated(ERROR)));
        String error = driver.findElements(ERROR).isEmpty() ? "" : driver.findElement(ERROR).getText();
        assertEquals("", error, "Valid checkout data was rejected");

        click(FINISH);
        assertEquals("Thank you for your order!", visible(dataTest("complete-header")).getText());
    }
}
