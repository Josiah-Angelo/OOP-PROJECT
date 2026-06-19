package com.example.userprototype.components;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class ThemeManager {
    
    private static final ThemeManager instance = new ThemeManager();
    
    private final StringProperty currentTheme = new SimpleStringProperty("Light");
    private final StringProperty currentFontSize = new SimpleStringProperty("Medium");
    
    private ThemeManager() {}
    
    public static ThemeManager getInstance() {
        return instance;
    }
    
    public StringProperty currentThemeProperty() {
        return currentTheme;
    }
    
    public StringProperty currentFontSizeProperty() {
        return currentFontSize;
    }
    
    public void setTheme(String theme) {
        currentTheme.set(theme);
    }
    
    public void setFontSize(String size) {
        currentFontSize.set(size);
    }
    
    public String getTheme() {
        return currentTheme.get();
    }
    
    public String getFontSize() {
        return currentFontSize.get();
    }
}
