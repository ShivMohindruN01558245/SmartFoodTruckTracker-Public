package ca.streeteats.innovators.smartfoodtrucktracker.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.customer.FeedbackFragment;

public class FeedbackActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback_host);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new FeedbackFragment())
                    .commit();
        }
    }
}
