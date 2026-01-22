package testpackage;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class testErrorMessage {


    Playwright playwright;
    Browser browser;
    Page page;
    String title;
    String environment;
    String url;

    @BeforeEach
    void setup(){

        // For different environments
        environment = System.getProperty("env", "production");

       switch (environment.toLowerCase()){
           case "production":
               url = "https://www.amaysim.com.au/";
               break;
           case "staging":
               url = "https://staging.amaysim.com.au/";
               break;
       }

       // For browser
        playwright = Playwright.create();
        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions().setHeadless(false);
        browser = playwright.chromium().launch(launchOptions);
        page = browser.newPage();

        page.navigate(url);
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

        title = page.title();
    }

    @AfterEach
    void closeSetup(){

        page.waitForTimeout(3000);
        browser.close();
        playwright.close();
    }

    @Test
    void shop7DayPlan() {

        // 1. Check the products from Shop All Plans page
        page.getByText("Shop all plans").click();

        // 2. Check that the 7-Day Mobile Plan is Visible
        assertThat(page.getByRole(AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("7 DAY SIM PLANS"))
        ).isVisible();

        // 3. Check that the 7-Day Sim Plans Buy Now Button is clickable
        page.locator("article.product-card a.btn-orange[href*='7-day-10gb']").click();

        // 4. Check that pick a new number option is visible
        page.locator("input[data-testid='number-option-1']").isVisible();

        // 5. Check that the pick a new number is clickable
        page.locator("span.css-15xa8x").nth(1).click();

        // 6. Check that Physical Sim radio button was already selected
        Locator physicalSimRadioButton = page.locator("input[name='simType'][value='USIM']");
        assertThat(physicalSimRadioButton).isChecked();

        // 7. Check that the checkout button is clickable
        Locator checkoutBtn = page.locator("a[data-testid='product-checkout-button']");
        checkoutBtn.click();

        // 8. Check that the page title is correct
        assertThat(page).hasTitle("Shopping Cart - amaysim Mobile");

        // 9. Check that the I'm new to amaysim checkbox is checked
        Locator newCustomerRadioBtn = page.locator("input[data-testid='existing-user-no']");
        assertThat(newCustomerRadioBtn).isChecked();

        // 10. Check that the user can fill in personal details
        Locator custTitle = page.locator("input[data-testid='title-selector']");
        Locator custFirstName = page.locator("input[data-first-name]");
        Locator custLastName = page.locator("input[data-last-name]");
        Locator custBirthDate = page.locator("input[data-dob]");
        Locator custEmail = page.locator("input[data-email-address]");
        Locator custPassword = page.locator("input[data-password]");
        Locator custContactNumber = page.locator("input[data-contact-number]");
        Locator custAddress = page.locator("input[placeholder^='e.g 123 George St Sydney NSW 2000']");

        custTitle.fill("Ms");
        Locator custTitleSuggestions = page.locator("#react-autowhatever-1 li");
        custTitleSuggestions.waitFor(new Locator.WaitForOptions().setTimeout(5000));
        custTitleSuggestions.first().click();
        custFirstName.fill("Test");
        custLastName.fill("Test");
        custBirthDate.fill("01/01/1991");
        custEmail.fill("angeltest123@gmail.com");
        custPassword.fill("p@s$w0rd1991");
        custContactNumber.fill("0412345678");

        custAddress.fill("Level 6 17-19 Bridge St, SYDNEY NSW 2000");
        Locator firstAddressSuggestion = page.locator("#react-autowhatever-1 li").first();
        firstAddressSuggestion.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(60000));
        firstAddressSuggestion.click();

        // 11. Check that the card is visible and clickable
        page.mouse().wheel(0, 2000);

        Frame stripeFrame = page.frames().stream()
                .filter(f -> f.url().contains("js.stripe.com/v3/elements-inner-payment"))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Stripe iframe not found"));

        Locator cardTab = stripeFrame.locator("#card-tab");
        cardTab.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        cardTab.hover();
        cardTab.click();

        // 12. Check that the user can fill in card details
        Locator cardNumber = stripeFrame.locator("#Field-numberInput");
        Locator cardExpiryDate = stripeFrame.locator("#Field-expiryInput");
        Locator cardSecurityCode = stripeFrame.locator("#Field-cvcInput");

        cardNumber.click();
        cardNumber.fill("4242424242424242");
        cardExpiryDate.click();
        cardExpiryDate.fill("01/27");
        cardSecurityCode.click();
        cardSecurityCode.fill("123");

        // 13. Check that the accept terms and condition is clickable
        Locator termsLabel = page.locator("label.css-1ne7y3i").filter(
                new Locator.FilterOptions().setHasText("I acknowledge that I have")
        );
        termsLabel.click();

        // 14. Verify that the failed credit card payments will be declined
        Locator payNowBtn = page.locator("button:has-text('pay now')");
        payNowBtn.click();

        // 15. Verify error message for failed credit card payments
        assertThat(page.locator("text=Credit Card payment failed")).isVisible();
        assertThat(page.locator("text=Your attempt to pay via Credit Card has failed. Please ensure you have enough funds and try again or use another credit card.")).isVisible();

    }
}
