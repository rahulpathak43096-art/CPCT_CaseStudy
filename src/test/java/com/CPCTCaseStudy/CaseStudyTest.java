
package com.CPCTCaseStudy;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import Utilites.Helper;
import library.Reusability;

public class CaseStudyTest {
    public WebDriver driver;
    private WebDriverWait wait;

    @BeforeTest
    public void setup() {
        // If Helper.startBrowser("Chrome") sets driver + options, keep it.
        // Otherwise consider adding stable options (headless optional).
        driver = Helper.startBrowser("Chrome");
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        driver.get("https://www.google.com/maps");
    }

    @Test
    public void CaseStudy() throws Exception {
        // b. Search for "Wankhede Stadium"
        WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(By.id("searchboxinput")));
        searchBox.clear();
        searchBox.sendKeys("Wankhede Stadium");
        searchBox.sendKeys(Keys.ENTER);

        // c. Save the screenshot
        Reusability.capturesscreenshot(driver, "Search Result of Wankhede Stadium");

        // Wait for the left info panel to load (entity title / category presence)
        // Title element can have data-attr; use a generic approach:
        WebElement titleEl = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//h1[contains(@class,'DUwDvf') or contains(@class,'x3xPvf')]")
        ));

        // d. Verify the Text "Stadium" appears somewhere in left frame (category chip)
        boolean stadiumPresent = false;
        try {
            WebElement categoryChip = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[contains(.,'Stadium')]")
            ));
            stadiumPresent = categoryChip.isDisplayed();
        } catch (Exception e) {
            stadiumPresent = false;
        }
        System.out.println(stadiumPresent ? "Test Verification SUCCESS" : "Test Verification Failed");

        // e. Verify Title contains "Wankhede Stadium - Google Maps"
        // Use contains to avoid exact match failures across locales
        String title = driver.getTitle();
        if (title != null && title.toLowerCase().contains("wankhede stadium") && title.toLowerCase().contains("google maps")) {
            System.out.println("Title Verification SUCCESS");
        } else {
            System.out.println("Title Verification Failed. Actual title: " + title);
        }

        // f. Print the ratings point and number of reviews
        // Rating often appears in an element with aria-label like "4.5 stars"
        String ratingText = "";
        String reviewsText = "";
        try {
            WebElement ratingEl = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[contains(@aria-label,'stars')]")
            ));
            ratingText = ratingEl.getAttribute("aria-label"); // e.g., "4.5 stars"
        } catch (Exception e) {
            // fallback: try text-based rating
            try {
                WebElement ratingEl2 = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//span[.='4.5' or contains(.,'.')]")
                ));
                ratingText = ratingEl2.getText();
            } catch (Exception ignored) {}
        }

        try {
            WebElement reviewsEl = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[contains(@aria-label,'reviews')]")
            ));
            reviewsText = reviewsEl.getAttribute("aria-label"); // e.g., "39,941 reviews"
        } catch (Exception e) {
            // fallback: try text-only reviews element
            try {
                WebElement reviewsEl2 = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//span[contains(.,'reviews')]")
                ));
                reviewsText = reviewsEl2.getText();
            } catch (Exception ignored) {}
        }

        System.out.println("Ratings point: " + ratingText);
        System.out.println("Number of reviews: " + reviewsText);

        // g. Verify that link "mumbaicricket.com" is present
        boolean sitePresent;
        try {
            WebElement siteLink = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//a[contains(@href,'mumbaicricket.com') or contains(.,'mumbaicricket.com')]")
            ));
            sitePresent = siteLink.isDisplayed();
        } catch (Exception e) {
            sitePresent = false;
        }
        System.out.println(sitePresent ? "Website Link Verification SUCCESS" : "Website Link Verification Failed");

        // h. Print the address appearing above the "mumbaicricket.com"
        // Addresses in Maps are shown in a chip/button; use a general locator and print text.
        try {
            WebElement addressChip = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[@data-item-id='address' or contains(@aria-label,'Address')]/div")
            ));
            System.out.println("Address is: " + addressChip.getText());
        } catch (Exception e) {
            // fallback generic address container (partial text)
            try {
                WebElement addressAlt = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(.,'Mumbai') and (contains(.,'400020') or contains(.,'Maharashtra'))]")
                ));
                System.out.println("Address is: " + addressAlt.getText());
            } catch (Exception ignored) {
                System.out.println("Address not found reliably.");
            }
        }

        // i. Verify that the phone number "022 2279 5500" is present
        boolean phonePresent;
        try {
            WebElement phoneChip = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[@data-item-id='phone']//div[contains(.,'022 2279 5500')]")
            ));
            phonePresent = phoneChip.isDisplayed();
        } catch (Exception e) {
            // fallback: search anywhere in the left pane
            try {
                WebElement phoneAlt = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(.,'022 2279 5500')]")
                ));
                phonePresent = phoneAlt.isDisplayed();
            } catch (Exception ignored) {
                phonePresent = false;
            }
        }
        System.out.println(phonePresent ? "Success: Phone number Found" : "Failed: Phone number Not Found");

        // j. Save the screenshot
        Reusability.capturesscreenshot(driver, "Test execution instant");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
