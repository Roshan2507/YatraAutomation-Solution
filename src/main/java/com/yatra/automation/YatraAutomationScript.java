package com.yatra.automation;

import java.time.Duration;
import java.util.List;
import java.util.Scanner;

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
		
		clickOnDepartureDate(wait);
		
		WebElement currentMonthWebElement =selectTheMonthFromCalendar(wait,0);
		WebElement nextMonthWebElement =selectTheMonthFromCalendar(wait,1);
		Thread.sleep(3000);
		
		String lowestPriceForCurrentMonth = getMeLowestPrice(currentMonthWebElement);
		String lowestPriceForNextMonth = getMeLowestPrice(nextMonthWebElement);
		System.out.println(lowestPriceForCurrentMonth);
		System.out.println(lowestPriceForNextMonth);
		compareTwoMonthsPrices(lowestPriceForCurrentMonth,lowestPriceForNextMonth);
		driver.quit();
		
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
			WebElement popUpElement =wait.until(ExpectedConditions.visibilityOfElementLocated(popUpLocator));
		WebElement crossLocator = popUpElement.findElement(By.xpath(".//img[@alt=\"cross\"]"));
		crossLocator.click();
		}
		catch(Exception e)
		{
			System.out.println("popup didn't came");
		}
	}
	
	public static String getMeLowestPrice(WebElement monthWebElement)
	{


		By priceLocator = By.xpath(".//span[contains(@class,\"custom-day-content\")]");

		List<WebElement> junePriceList = monthWebElement.findElements(priceLocator);
		
		int lowestPrice = Integer.MAX_VALUE;
		WebElement priceElement =null;

		for (WebElement price : junePriceList) 
		{
			// System.out.println(price.getText());

			String priceString = price.getText();
			if (priceString.length() > 0) 
			{
				String stringPrices = priceString.replace("₹", "").replace(",", "");
			//	System.out.println(stringPrices);
				int priceInt = Integer.parseInt(stringPrices);
				if (priceInt < lowestPrice) 
				{
					lowestPrice = priceInt;
					priceElement=price;
				}

			}

		}
		WebElement dateElement =priceElement.findElement(By.xpath(".//../.."));
		
		String result =dateElement.getAttribute("aria-label")+"---Price is :Rs"+lowestPrice;
		String res = result.replace("Choose", "");
		return res;
		
	}
	
	public static WebElement selectTheMonthFromCalendar(WebDriverWait wait,int index)
	{
		By calendarMonthsLocator =By.xpath("//div[contains(@class,\"react-datepicker__month-container\")]");
		List<WebElement> calendarMonthsList = wait.
				until(ExpectedConditions.visibilityOfAllElementsLocatedBy(calendarMonthsLocator));
	//	System.out.println(calendarMonthsList.size());
		WebElement monthCalendarWebElement =calendarMonthsList.get(index);
		return monthCalendarWebElement;
	}
	
	public static void compareTwoMonthsPrices(String currentMonthPrices, String nextMonthPrices)
	{
		int currentMonthRSIndex =currentMonthPrices.indexOf("Rs");
		int nextMonthRSIndex =nextMonthPrices.indexOf("Rs");
		
		String currentPrice =currentMonthPrices.substring(currentMonthRSIndex + 2);
		String nextPrice =nextMonthPrices.substring(nextMonthRSIndex + 2);
		
		int current =Integer.parseInt(currentPrice);
		int next =Integer.parseInt(nextPrice);
		
		if(current<next)
		{
			System.out.println("The lowest price for two month is : "+current);
		}
		else if(current==next)
		{
			System.out.println("Price is same for both month");

		}
		else
		{
			System.out.println("The lowest price for two month is : "+next);

		}

	
	}

	
}
