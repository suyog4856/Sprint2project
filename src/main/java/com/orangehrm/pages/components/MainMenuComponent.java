package com.orangehrm.pages.components;

import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class MainMenuComponent extends BasePage {
    private static final By MENU_ITEMS = By.cssSelector("ul.oxd-main-menu li a.oxd-main-menu-item");
    private static final By MENU_ITEM_NAMES = By.cssSelector("ul.oxd-main-menu li a.oxd-main-menu-item span.oxd-main-menu-item--name");
    private static final By ACTIVE_MENU_ITEM = By.cssSelector("ul.oxd-main-menu li a.oxd-main-menu-item.active span.oxd-main-menu-item--name");

    public MainMenuComponent(WebDriver driver) {
        super(driver);
    }

    public List<String> getMenuItemNames() {
        wait.visible(MENU_ITEMS);
        List<String> names = new ArrayList<>();
        for (WebElement el : driver.findElements(MENU_ITEM_NAMES)) {
            String t = el.getText().trim();
            if (!t.isEmpty()) names.add(t);
        }
        return names;
    }

    public void clickMenuItem(String menuName) {
        By item = By.xpath("//ul[contains(@class,'oxd-main-menu')]//a[.//span[normalize-space()='" + menuName + "']]");
        wait.clickable(item).click();
        wait.waitForLoadersGone();
    }

    public String getActiveMenuName() {
        List<WebElement> els = driver.findElements(ACTIVE_MENU_ITEM);
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }
}
