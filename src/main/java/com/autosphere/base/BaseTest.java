package com.autosphere.base;

import org.openqa.selenium.WebDriver;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import com.autosphere.pages.LoginPage;
import com.autosphere.utils.ConfigReader;

import io.github.bonigarcia.wdm.WebDriverManager;

public class BaseTest {
	
	protected  WebDriver driver;
	
	@BeforeClass
	public void setup() {
		WebDriverManager.chromedriver().setup();
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--incognito");
		driver = new ChromeDriver(options);
		driver.get(ConfigReader.getUrl()); 
		driver.manage().window().maximize();
	}
	
	public void login() {
	    LoginPage loginPage = new LoginPage(driver);
	    loginPage.enterUserName(ConfigReader.getUsername());
	    loginPage.enterPassword(ConfigReader.getPassword());
	    loginPage.clickLoginButton();
	}
	
	@AfterClass
	public void teardown() {
		//driver.close();
		driver.quit();
	}
}
