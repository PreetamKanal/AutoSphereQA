package com.autosphere.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigReader {


	    private static Properties properties = new Properties();

	    static {
	        try {
	            FileInputStream fin = new FileInputStream("src/main/resources/config.properties");
	            properties.load(fin);
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
	    }

	    public static String getUrl() {
	        return properties.getProperty("url");
	    }

	    public static String getUsername() {
	        return properties.getProperty("username");
	    }

	    public static String getPassword() {
	        return properties.getProperty("password");
	    }
	
}
