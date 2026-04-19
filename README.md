# AutoSphereQA - Selenium Test Automation Framework

## About
This framework automates testing of SauceDemo e-commerce application.

## Tech Stack
- Java
- Selenium WebDriver
- TestNG
- Maven
- WebDriverManager

## Project Structure
src/main/java
   com.autosphere.base    → BaseTest
   com.autosphere.pages   → Page classes (POM)
   com.autosphere.utils   → ConfigReader
src/test/java
   com.autosphere.tests   → Test classes
src/main/resources
   config.properties      → Configuration

## Prerequisites
- Java JDK 17+
- Maven
- Chrome Browser

## How to Run
mvn clean test

## Test Cases
- Login Test - valid and invalid login
- Product Test - add to cart
- Cart Test - verify cart items
- Checkout Test - complete order flow