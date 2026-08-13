package com.yatra.automation;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class YatraAutomationScript {

	public static void main(String[] args) throws InterruptedException 
	{
		

		ChromeOptions cmoptions = new ChromeOptions();
		cmoptions.addArguments("--disable-notifications");

		WebDriver driver = new ChromeDriver(cmoptions);
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
		
		driver.get("https://www.yatra.com");
		driver.manage().window().maximize();
		
		closePopUp(wait);
		
		// Select Return Flight Type
		selectReturnFlightType(wait);
		Thread.sleep(1000);
		
		clickOnDepartureDate(wait);
		
		WebElement currentMonthWebElement = selectTheMonthFromCalendar(wait, 0);
		WebElement nextMonthWebElement = selectTheMonthFromCalendar(wait, 1);
		Thread.sleep(3000);
		
		String lowestPriceForCurrentMonth = getMeLowestPrice(currentMonthWebElement);
		String lowestPriceForNextMonth = getMeLowestPrice(nextMonthWebElement);
		System.out.println("Current Month: " + lowestPriceForCurrentMonth);
		System.out.println("Next Month: " + lowestPriceForNextMonth);
		compareTwoMonthsPrices(lowestPriceForCurrentMonth, lowestPriceForNextMonth);
		
		// Close the calendar after selecting departure date
		driver.findElement(By.xpath("//body")).sendKeys(org.openqa.selenium.Keys.ESCAPE);
		Thread.sleep(1000);
		
		// Now select return date
		clickOnReturnDate(wait);
		Thread.sleep(2000);
		selectReturnDateFromCalendar(wait);
		
		// Close the calendar
		driver.findElement(By.xpath("//body")).sendKeys(org.openqa.selenium.Keys.ESCAPE);
		Thread.sleep(1000);
		
		// Search for flights
		searchFlights(wait);
		Thread.sleep(3000);
		
		// Select and book the cheapest outbound flight
		bookCheapestFlight(wait, "outbound");
		Thread.sleep(2000);
		
		// Select and book the cheapest return flight
		bookCheapestFlight(wait, "return");
		Thread.sleep(2000);
		
		// Proceed to passenger details
		proceedToPassengerDetails(wait);
		Thread.sleep(2000);
		
		// Fill passenger details (sample data)
		fillPassengerDetails(wait, "John", "Doe", "john.doe@example.com", "9876543210");
		Thread.sleep(2000);
		
		// Review and confirm booking
		confirmBooking(wait);
		
		driver.quit();
		
	}
	
	public static void selectReturnFlightType(WebDriverWait wait)
	{
		try {
			By returnFlightRadioButtonLocator = By.xpath("//input[@id='roundtrip']");
			WebElement returnFlightRadioButton = wait.until(ExpectedConditions.elementToBeClickable(returnFlightRadioButtonLocator));
			returnFlightRadioButton.click();
			System.out.println("Return flight type selected");
		} catch (Exception e) {
			System.out.println("Return flight option not found or already selected: " + e.getMessage());
		}
	}
	
	public static void clickOnDepartureDate(WebDriverWait wait)
	{

		By departureDateButtonLocator = By.xpath("//div[@aria-label=\"Departure Date inputbox\"]");

		
		WebElement departureDateButton = wait.until(ExpectedConditions.elementToBeClickable(departureDateButtonLocator));
		departureDateButton.click();
		
	}

	public static void closePopUp(WebDriverWait wait)
	{
		
		By popUpLocator =By.xpath("//div[contains(@class,\"style_popup__a7PrI\")]");
		try {
			WebElement popUpElement = wait.until(ExpectedConditions.visibilityOfElementLocated(popUpLocator));
			WebElement crossLocator = popUpElement.findElement(By.xpath(".//img[@alt=\"cross\"]"));
			crossLocator.click();
		}
		catch(Exception e)
		{
			System.out.println("Popup didn't appear");
		}
	}
	
	public static String getMeLowestPrice(WebElement monthWebElement)
	{


		By priceLocator = By.xpath(".//span[contains(@class,\"custom-day-content\")]");

		List<WebElement> junePriceList = monthWebElement.findElements(priceLocator);
		
		int lowestPrice = Integer.MAX_VALUE;
		WebElement priceElement = null;

		for (WebElement price : junePriceList) 
		{
			String priceString = price.getText();
			if (priceString.length() > 0) 
			{
				String stringPrices = priceString.replace("₹", "").replace(",", "");
				int priceInt = Integer.parseInt(stringPrices);
				if (priceInt < lowestPrice) 
				{
					lowestPrice = priceInt;
					priceElement = price;
				}

			}

		}
		WebElement dateElement = priceElement.findElement(By.xpath(".//../.."));
		
		String result = dateElement.getAttribute("aria-label") + "---Price is :Rs" + lowestPrice;
		String res = result.replace("Choose", "");
		return res;
		
	}
	
	public static WebElement selectTheMonthFromCalendar(WebDriverWait wait, int index)
	{
		By calendarMonthsLocator = By.xpath("//div[contains(@class,\"react-datepicker__month-container\")]");
		List<WebElement> calendarMonthsList = wait.
				until(ExpectedConditions.visibilityOfAllElementsLocatedBy(calendarMonthsLocator));
		WebElement monthCalendarWebElement = calendarMonthsList.get(index);
		return monthCalendarWebElement;
	}
	
	public static void compareTwoMonthsPrices(String currentMonthPrices, String nextMonthPrices)
	{
		int currentMonthRSIndex = currentMonthPrices.indexOf("Rs");
		int nextMonthRSIndex = nextMonthPrices.indexOf("Rs");
		
		String currentPrice = currentMonthPrices.substring(currentMonthRSIndex + 2);
		String nextPrice = nextMonthPrices.substring(nextMonthRSIndex + 2);
		
		int current = Integer.parseInt(currentPrice);
		int next = Integer.parseInt(nextPrice);
		
		if(current < next)
		{
			System.out.println("The lowest price for two months is : " + current);
		}
		else if(current == next)
		{
			System.out.println("Price is same for both months");

		}
		else
		{
			System.out.println("The lowest price for two months is : " + next);

		}

	
	}

	public static void clickOnReturnDate(WebDriverWait wait)
	{
		try {
			By returnDateButtonLocator = By.xpath("//div[@aria-label=\"Return Date inputbox\"]");
			WebElement returnDateButton = wait.until(ExpectedConditions.elementToBeClickable(returnDateButtonLocator));
			returnDateButton.click();
			System.out.println("Return date field clicked");
		} catch (Exception e) {
			System.out.println("Failed to click on return date: " + e.getMessage());
		}
	}

	public static void selectReturnDateFromCalendar(WebDriverWait wait)
	{
		try {
			By returnDateLocator = By.xpath("//button[contains(text(), '20')]");
			WebElement returnDate = wait.until(ExpectedConditions.elementToBeClickable(returnDateLocator));
			returnDate.click();
			System.out.println("Return date selected");
		} catch (Exception e) {
			System.out.println("Failed to select return date: " + e.getMessage());
		}
	}

	public static void searchFlights(WebDriverWait wait)
	{
		try {
			By searchButtonLocator = By.xpath("//button[contains(text(), 'Search')]");
			WebElement searchButton = wait.until(ExpectedConditions.elementToBeClickable(searchButtonLocator));
			searchButton.click();
			System.out.println("Flight search initiated");
		} catch (Exception e) {
			System.out.println("Failed to click search button: " + e.getMessage());
		}
	}

	public static void bookCheapestFlight(WebDriverWait wait, String flightType)
	{
		try {
			By flightOptionLocator = By.xpath("//button[contains(text(), 'Book')]");
			List<WebElement> flightOptions = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(flightOptionLocator));
			
			if (!flightOptions.isEmpty()) {
				flightOptions.get(0).click();
				System.out.println(flightType + " flight booked");
			}
		} catch (Exception e) {
			System.out.println("Failed to book " + flightType + " flight: " + e.getMessage());
		}
	}

	public static void proceedToPassengerDetails(WebDriverWait wait)
	{
		try {
			By proceedButtonLocator = By.xpath("//button[contains(text(), 'Proceed')]");
			WebElement proceedButton = wait.until(ExpectedConditions.elementToBeClickable(proceedButtonLocator));
			proceedButton.click();
			System.out.println("Proceeded to passenger details");
		} catch (Exception e) {
			System.out.println("Failed to proceed to passenger details: " + e.getMessage());
		}
	}

	public static void fillPassengerDetails(WebDriverWait wait, String firstName, String lastName, String email, String phone)
	{
		try {
			By firstNameLocator = By.xpath("//input[contains(@name, 'firstName')]");
			By lastNameLocator = By.xpath("//input[contains(@name, 'lastName')]");
			By emailLocator = By.xpath("//input[contains(@name, 'email')]");
			By phoneLocator = By.xpath("//input[contains(@name, 'phone')]");
			
			WebElement firstNameField = wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameLocator));
			firstNameField.sendKeys(firstName);
			
			WebElement lastNameField = wait.until(ExpectedConditions.visibilityOfElementLocated(lastNameLocator));
			lastNameField.sendKeys(lastName);
			
			WebElement emailField = wait.until(ExpectedConditions.visibilityOfElementLocated(emailLocator));
			emailField.sendKeys(email);
			
			WebElement phoneField = wait.until(ExpectedConditions.visibilityOfElementLocated(phoneLocator));
			phoneField.sendKeys(phone);
			
			System.out.println("Passenger details filled");
		} catch (Exception e) {
			System.out.println("Failed to fill passenger details: " + e.getMessage());
		}
	}

	public static void confirmBooking(WebDriverWait wait)
	{
		try {
			By confirmButtonLocator = By.xpath("//button[contains(text(), 'Confirm')]");
			WebElement confirmButton = wait.until(ExpectedConditions.elementToBeClickable(confirmButtonLocator));
			confirmButton.click();
			System.out.println("Booking confirmed successfully");
		} catch (Exception e) {
			System.out.println("Failed to confirm booking: " + e.getMessage());
		}
	}

	
}