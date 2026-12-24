package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.Select;

/** Requirement R2: products can be sorted. */
class SortTest extends BaseTest {

    @Test
    @DisplayName("TC-07 Sort by price, low to high")
    void tc07_sortByPriceLowToHigh() {
        loginAsValidUser();
        new Select(visible(dataTest("product-sort-container"))).selectByValue("lohi");

        List<Double> expected = prices().stream().sorted().toList();
        becomesTrue(d -> prices().equals(expected));
        assertEquals(expected, prices(), "Prices are not in ascending order");
    }

    private List<Double> prices() {
        return driver.findElements(dataTest("inventory-item-price")).stream()
                .map(e -> Double.parseDouble(e.getText().replace("$", "")))
                .toList();
    }
}
