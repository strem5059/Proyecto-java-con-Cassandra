/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mongoverano2026.utiles;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigFile {
    private final String filename;
    
    public ConfigFile(String filename){
        this.filename = filename;
    }
    
    public Properties readPropertiesFile() throws IOException  {
        Properties properties = null;
        try(InputStream inputStream = ConfigFile.class.getClassLoader().getResourceAsStream(this.filename)) {
            properties = new Properties();
            properties.load(inputStream);
        } catch (Exception e) {
        }
        
        return properties;
    }
    
}