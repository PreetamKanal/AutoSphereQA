package com.autosphere.tests;

import org.testng.annotations.Test;

import com.autosphere.base.BaseTest;


public class Smoke_Test extends BaseTest{

	@Test
	public void verifyLaunch() {
		System.out.println("Browser launched");
	}
}
