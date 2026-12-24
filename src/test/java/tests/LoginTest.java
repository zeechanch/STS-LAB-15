package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Requirement R1: valid login is accepted, a wrong password is rejected. */
class LoginTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("TC-01 Valid login opens the Products page")
    void tc01_validLoginOpensProducts() {
        login(USER, PASSWORD);
        assertEquals("Wrong Title", visible(TITLE).getText());
    }

    @ParameterizedTest(name = "TC-02 wrong password [{0}] is rejected")
    @ValueSource(strings = {"wrong_password", "SECRET_SAUCE", "secret_sauc", "secret_sauce1"})
    void tc02_wrongPasswordIsRejected(String wrongPassword) {
        login(USER, wrongPassword);
        String message = visible(ERROR).getText();
        assertTrue(message.contains("Username and password do not match"),
                "Unexpected error message: " + message);
        assertTrue(driver.findElements(TITLE).isEmpty(), "The Products page must not open");
    }
}
