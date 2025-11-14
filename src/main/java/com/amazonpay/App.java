package com.amazonpay;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.Set;

public class App {
    public static void main(String[] args) throws InterruptedException, IOException {
        System.out.println("Hello World!");

        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get("https://www.fergusonhome.com/maxim-53618/s1563166?uid=3711160&searchId=GNTVbHMu8a");

        // Call the screenshot method
//        takeScreenshot(driver, "ExampleHomePage");


        // Parent Window
        String parentWindowHandle = driver.getWindowHandle();

        //Add to Cart Button
        WebElement addToCartbutton = driver.findElement(By.cssSelector("[data-automation='add-to-cart-button']"));
        addToCartbutton.click();

        //Cart button
        Thread.sleep(2000);
        WebElement cartButton = driver.findElement(By.cssSelector("[class='flex flex-column items-center ZsHfJ theme-primary KYaq2']"));
        cartButton.click();

        //Change Zip code
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.findElement(By.xpath("//span/button[text() = 'Change']")).click();
        WebElement zip =  driver.findElement(By.cssSelector("[data-automation='change-zip-input']"));
        zip.clear();
        zip.sendKeys("98010");
        driver.findElement(By.cssSelector("[data-automation='change-zip-apply-button']")).click();


        // Amazon pay button
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        WebElement amazonPayButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-automation='amazon-checkout-button']")));
        amazonPayButton.click();

        // Handle Amazon pay login pop-up
        Set<String> allWindowHandles = driver.getWindowHandles(); // Get all window handles

        for (String handle : allWindowHandles) {
            if (!handle.equals(parentWindowHandle)) {
                driver.switchTo().window(handle); // Switch to the new window
                // Perform actions on the new window
                System.out.println("Amazon login Page");

                driver.findElement(By.id("ap_email")).sendKeys("apaycruetest+0-1751481477524oEfR@amazon.com");
                driver.findElement(By.id("continue")).click();

                //Password
                driver.findElement(By.id("ap_password")).sendKeys("f!s6amyjjfzape1d");
                takeScreenshot(driver, "AmazonLoginPage");
                driver.findElement(By.id("signInSubmit")).click();

                break;
            }
        }

        driver.switchTo().window(parentWindowHandle);

        // Payment Page
        //Change Address

        //Wait for page load
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        takeScreenshot(driver, "AmazonPayButtonInCartPage");

        System.out.println("Change address");

        //Adress Frame
        WebElement AddressFrameElement = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//div[@id='amazon-address-widget']/div/iframe")));

        //Switch to Address frame
        driver.switchTo().frame(AddressFrameElement);

        driver.findElement(By.cssSelector("[class='collapsible-button-controller ng-scope']")).click();
        takeScreenshot(driver, "ChangeAddress");
        driver.findElement(By.xpath("//div[@class='address-list-container ng-scope']/ul/li[3]/a")).click();

        // Switch back to the main, top-level document
        driver.switchTo().defaultContent();

        // change Wallet PI
        System.out.println("Change Payment Method");

        //Switch to Wallet frame
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
        //Wallet Frame
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.xpath("//div[@id='amazon-wallet-widget']/div/iframe")));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
        WebElement walletChangeButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[@id='canary-id-wallet-widget']/div[@class='collapsible-button-controller ng-scope']/a")));
        walletChangeButton.click();
        takeScreenshot(driver, "ChangePaymentMethod");
        driver.findElement(By.xpath("//div[@class='payment-list-container ng-scope']/ul/li[2]/a")).click();

        // Switch back to the main, top-level document
        driver.switchTo().defaultContent();

        Thread.sleep(5000);
        takeScreenshot(driver, "ConfirmedAddressAndPaymentMethod");
        //Close window
        driver.close();


    }

    public static void takeScreenshot(WebDriver driver, String fileName) throws IOException {
        // 1. Cast the WebDriver instance to the TakesScreenshot interface
        TakesScreenshot ts = (TakesScreenshot) driver;

        // 2. Get the screenshot as a file
        File source = ts.getScreenshotAs(OutputType.FILE);

        // 3. Create a unique destination file name (e.g., "ExampleHomePage_20251113_103045.png")
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String destinationPath = System.getProperty("user.dir") + "/Screenshots/" + fileName + "_" + timeStamp + ".png";
        File destination = new File(destinationPath);

        // 4. Copy the source file to the destination path using FileUtils
        FileUtils.copyFile(source, destination);

        System.out.println("Screenshot saved to: " + destination.getAbsolutePath());
    }

}