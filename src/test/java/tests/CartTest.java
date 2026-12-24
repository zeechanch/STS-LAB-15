package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Requirements R3 (add to cart) and R4 (remove from cart). */
class CartTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("TC-03 Add one product: badge shows 1")
    void tc03_addProductShowsBadge() {
        loginAsValidUser();
        click(ADD_BACKPACK);
        assertEquals("1", visible(CART_BADGE).getText());
    }

    @Test
    @DisplayName("TC-04 Remove the product: badge disappears")
    void tc04_removeProductClearsBadge() {
        loginAsValidUser();
        click(ADD_BACKPACK);
        assertEquals("1", visible(CART_BADGE).getText());

        click(REMOVE_BACKPACK);
        assertTrue(becomesTrue(ExpectedConditions.invisibilityOfElementLocated(CART_BADGE)),
                "The badge is still shown after the product was removed");
    }
}
