package ca.streeteats.innovators.smartfoodtrucktracker.common;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.common.SettingActivity;

@RunWith(AndroidJUnit4.class)
public class SettingActivityTest {

    @Test
    public void testBackButtonIsDisplayed() {
        ActivityScenario.launch(SettingActivity.class);

        Espresso.onView(ViewMatchers.withId(R.id.btn_back))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testToggleLockPortraitSwitch() {
        ActivityScenario.launch(SettingActivity.class);

        Espresso.onView(ViewMatchers.withId(R.id.switchLockPortrait))
                .perform(ViewActions.click())
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testToggleNotificationSwitch() {
        ActivityScenario.launch(SettingActivity.class);

        Espresso.onView(ViewMatchers.withId(R.id.switchNotifications))
                .perform(ViewActions.click())
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testClickThemeSelectorOpensDialog() {
        ActivityScenario.launch(SettingActivity.class);

        Espresso.onView(ViewMatchers.withId(R.id.themeSelector))
                .perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withText("Choose Theme"))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testClickFontSizeSelectorOpensDialog() {
        ActivityScenario.launch(SettingActivity.class);

        Espresso.onView(ViewMatchers.withId(R.id.fontSizeSelector))
                .perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withText("Choose Font Size"))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }
}
