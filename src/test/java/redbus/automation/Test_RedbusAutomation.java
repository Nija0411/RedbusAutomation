package redbus.automation;

import io.qameta.allure.Description;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class Test_RedbusAutomation {
    WebDriver driver;

    @BeforeTest
    public void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        driver.get("https://www.redbus.in/");
    }

    @AfterTest
    public void closeBrowser() {
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        driver.quit();
    }

    @Test(priority = 1)
    @Description("Select a City ")
    public void selectFromCity() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//div[contains(@class,'srcDestWrapper') and @role='button'])[1]"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(@class,'searchSuggestionWrapper')]")));

        WebElement fromField = driver.switchTo().activeElement();
        fromField.sendKeys("Bangalore");

        By locationCategories = By.xpath("//div[contains(@class,'searchCategory')]");
        List<WebElement> categoryLists = wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(locationCategories, 1));

        System.out.println(categoryLists.size());

        WebElement categoryToSelect = categoryLists.get(0);

        By searchLocationList = By.xpath(".//div[contains(@class,'listHeader')]");

        List<WebElement> allLocations = categoryToSelect.findElements(searchLocationList);
        System.out.println(allLocations.size());

        for (WebElement location : allLocations) {
            String locationSelected = location.getText();
            if (locationSelected.equalsIgnoreCase("Madiwala, Bangalore")) {
                location.click();
                System.out.println("From Location: " + locationSelected);
                break;
            }
        }
    }

    @Test(priority = 2)
    @Description("Select To City")
    public void selectToCity() {
        System.out.println("--------------------------------------------------------");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement toField = driver.switchTo().activeElement();
        toField.sendKeys("Pune");

        By locationCategories = By.xpath("//div[contains(@class,'searchCategory')]");
        List<WebElement> categoryLists = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locationCategories));
        System.out.println(categoryLists.size());

        WebElement categoryToSelect = categoryLists.get(0);
        By searchLocationList = By.xpath(".//div[@role='heading' and @aria-label]");

        List<WebElement> allLocations = categoryToSelect.findElements(searchLocationList);

        for (WebElement location : allLocations) {
            String locationToSelect = location.getAttribute("aria-label").trim();
            if (locationToSelect.equalsIgnoreCase("Pune")) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", location);
                System.out.println("To Location: " + locationToSelect);
                break;
            }
        }
    }

    @Test(priority = 3)
    @Description("Select Date")
    public void selectDate() {
        System.out.println("--------------------------------------------------------");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        WebElement dateSelector = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[contains(@class,'dateInputWrapper')]")));
        dateSelector.click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//ul[starts-with(@class,'datesWrap')]")));
        String currentMonthYear = driver.findElement(By.xpath("//p[contains(@class,'monthYear')]")).getText();

        while (!currentMonthYear.equals("December 2025")) {
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//i[starts-with(@aria-label,'Next month')]"))).click();
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.xpath("//p[contains(@class,'monthYear')]"), ""));
            currentMonthYear = driver.findElement(By.xpath("//p[contains(@class,'monthYear')]")).getText();
        }

        //Select 10th Date
        By dateToSelect = By.xpath("(//li[starts-with(@class,'dateItem')])[10]");
        driver.findElement(dateToSelect).click();
    }

    @Test(priority = 4)
    @Description("Click Search Button")
    public void clickSearch() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[starts-with(@class,'primaryButton')]"))).click();
    }

    @Test(priority = 5)
    @Description("Apply Filter")
    public void applyFilter() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        WebElement primoButtom = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[contains(text(),'Primo Bus')]")));
        primoButtom.click();

        By subTitleLocator = By.xpath("//span[contains(@class,'subtitle')]");

        WebElement subTitle = null;
        if (wait.until(ExpectedConditions.textToBePresentInElementLocated(subTitleLocator, "buses"))) {
            subTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(subTitleLocator));
        }
        System.out.println(subTitle.getText());
    }

    @Test(priority = 6)
    @Description("Get a List of buses")
    public void getBusList() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        //gives the rows and busName will give the busses
        By tuppleWareLocator = By.xpath("//li[contains(@class,'tupleWrapper')]");
        By busNamesXpath = By.xpath(".//div[contains(@class,'travelsName')]");

        //find out all bus rows present
        List<WebElement> allRows = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(tuppleWareLocator));
        System.out.println("Total rows found: " + allRows.size());

        for (WebElement row : allRows) {
            //find out bus from rows, locator chaining
            System.out.println(row.findElement(busNamesXpath).getText());
        }

        //Scroll into the view to handle lazy loading in case of more number of busses
        JavascriptExecutor jse = (JavascriptExecutor) driver;
        jse.executeScript("arguments[0].scrollIntoView({behaviour:'smooth'})", allRows.get(allRows.size() - 2));

        try {
            List<WebElement> newRows = wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(tuppleWareLocator, allRows.size()));
            System.out.println("New buses found: " + newRows.size());
        } catch (TimeoutException e) {
            System.out.println("No more buses found");
        }
    }
}