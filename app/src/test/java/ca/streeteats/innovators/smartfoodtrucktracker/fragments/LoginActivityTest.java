package ca.streeteats.innovators.smartfoodtrucktracker.fragments;

import android.content.Context;
import android.content.Intent;
import android.os.Looper;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import com.google.firebase.FirebaseApp;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowActivity;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.TestApplication;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.LoginActivity;

import static org.junit.Assert.*;

@Config(sdk = 33, application = TestApplication.class)
@RunWith(RobolectricTestRunner.class)
public class LoginActivityTest {

    private ActivityScenario<LoginActivity> scenario;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        FirebaseApp.initializeApp(context);

        scenario = ActivityScenario.launch(LoginActivity.class);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    // --- View Initialization Test ---

    @Test
    public void testViewsAreInitialized() {
        scenario.onActivity(activity -> {
            assertNotNull(activity.findViewById(R.id.input_email));
            assertNotNull(activity.findViewById(R.id.input_password));
            assertNotNull(activity.findViewById(R.id.button_login));
            assertNotNull(activity.findViewById(R.id.checkbox_remember));
            assertNotNull(activity.findViewById(R.id.show_password));
            assertNotNull(activity.findViewById(R.id.signup_link));
            assertNotNull(activity.findViewById(R.id.button_google));
        });
    }

    // --- Input Validation Test ---

    @Test
    public void testInvalidEmailShowsError() {
        scenario.onActivity(activity -> {
            EditText email = activity.findViewById(R.id.input_email);
            email.setText("invalid");

            activity.findViewById(R.id.button_login).performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();

            assertNotNull(email.getError());
        });
    }

    // --- Checkbox State Test ---

    @Test
    public void testRememberCheckboxDefaultState() {
        scenario.onActivity(activity -> {
            CheckBox remember = activity.findViewById(R.id.checkbox_remember);
            assertFalse(remember.isChecked());
        });
    }

    // --- Password Visibility Toggle Test ---

    @Test
    public void testShowPasswordToggle() {
        scenario.onActivity(activity -> {
            EditText passwordInput = activity.findViewById(R.id.input_password);
            ImageView toggle = activity.findViewById(R.id.show_password);

            // Initially hidden
            assertTrue(passwordInput.getTransformationMethod() instanceof android.text.method.PasswordTransformationMethod);

            // Show password
            toggle.performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(passwordInput.getTransformationMethod() instanceof android.text.method.HideReturnsTransformationMethod);

            // Hide password again
            toggle.performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(passwordInput.getTransformationMethod() instanceof android.text.method.PasswordTransformationMethod);
        });
    }

    // --- Navigation Test ---

    @Test
    public void testSignupLinkLaunchesRegisterActivity() {
        scenario.onActivity(activity -> {
            TextView signup = activity.findViewById(R.id.signup_link);
            assertNotNull(signup);

            signup.performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();

            ShadowActivity shadowActivity = Shadows.shadowOf(activity);
            Intent nextStartedActivity = shadowActivity.getNextStartedActivity();

            assertNotNull(nextStartedActivity);
            assertEquals(
                    "ca.streeteats.innovators.smartfoodtrucktracker.activities.RegisterActivity",
                    nextStartedActivity.getComponent().getClassName()
            );
        });
    }
}
