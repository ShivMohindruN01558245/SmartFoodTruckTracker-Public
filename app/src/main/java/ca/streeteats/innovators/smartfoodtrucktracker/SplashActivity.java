/*Full Name: Renz Jubran Abdul Baki, Shiv Mohindru, Arya Ketankumar Patel, Newkarin Rai
. student ID: n01556548, n01558245, n01540737, n01558307. Section Number: Group 3 */

package ca.streeteats.innovators.smartfoodtrucktracker;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 3000; // 3 seconds
    private Handler animationHandler = new Handler();
    private List<ImageView> smokeParticles = new ArrayList<>();
    private AnimatorSet mainAnimatorSet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Hide status bar for full screen experience
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.activity_splash);

        // Initialize views
        ImageView truckIcon = findViewById(R.id.truck_icon);
        TextView appTitle = findViewById(R.id.app_title);
        TextView subtitle = findViewById(R.id.subtitle);
        TextView loadingText = findViewById(R.id.loading_text);

        // Initialize smoke particles
        smokeParticles.add(findViewById(R.id.smoke1));
        smokeParticles.add(findViewById(R.id.smoke2));
        smokeParticles.add(findViewById(R.id.smoke3));
        smokeParticles.add(findViewById(R.id.smoke4));

        // Create main animation set that will run for the entire splash duration
        mainAnimatorSet = new AnimatorSet();

        // Start all animations
        startTruckAnimation(truckIcon);
        startSmokeAnimation();
        startTextAnimations(appTitle, subtitle, loadingText);

        // Set the total duration for the main animation
        mainAnimatorSet.setDuration(SPLASH_DURATION);

        // Navigate to main activity after splash duration
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashActivity.this, MainPage.class);
                startActivity(intent);
                // Add transition animation
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            }
        }, SPLASH_DURATION);
    }

    private void startTruckAnimation(ImageView truckIcon) {
        // Initial scale animation - truck enters the scene
        truckIcon.setScaleX(0.3f);
        truckIcon.setScaleY(0.3f);
        ObjectAnimator scaleInX = ObjectAnimator.ofFloat(truckIcon, "scaleX", 0.3f, 1f);
        ObjectAnimator scaleInY = ObjectAnimator.ofFloat(truckIcon, "scaleY", 0.3f, 1f);
        scaleInX.setDuration(800);
        scaleInY.setDuration(800);
        scaleInX.setInterpolator(new OvershootInterpolator());
        scaleInY.setInterpolator(new OvershootInterpolator());

        // Continuous bouncing animation for the entire duration
        ObjectAnimator bounceY = ObjectAnimator.ofFloat(truckIcon, "translationY", 0f, -8f, 0f);
        bounceY.setDuration(1000);
        bounceY.setRepeatCount(ValueAnimator.INFINITE);
        bounceY.setRepeatMode(ValueAnimator.REVERSE);
        bounceY.setInterpolator(new AccelerateDecelerateInterpolator());
        bounceY.setStartDelay(800); // Start after scale in

        // Slight rotation to simulate engine vibration
        ObjectAnimator rotation = ObjectAnimator.ofFloat(truckIcon, "rotation", -0.5f, 0.5f);
        rotation.setDuration(150);
        rotation.setRepeatCount(ValueAnimator.INFINITE);
        rotation.setRepeatMode(ValueAnimator.REVERSE);
        rotation.setStartDelay(800); // Start after scale in

        // Horizontal movement - truck moving slightly forward and back
        ObjectAnimator moveX = ObjectAnimator.ofFloat(truckIcon, "translationX", 0f, 5f, 0f);
        moveX.setDuration(2000);
        moveX.setRepeatCount(ValueAnimator.INFINITE);
        moveX.setRepeatMode(ValueAnimator.REVERSE);
        moveX.setStartDelay(800);

        // Start all truck animations
        scaleInX.start();
        scaleInY.start();
        bounceY.start();
        rotation.start();
        moveX.start();
    }

    private void startSmokeAnimation() {
        // Continuously emit smoke particles for the entire splash duration
        animationHandler.post(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < smokeParticles.size(); i++) {
                    final ImageView smoke = smokeParticles.get(i);
                    animationHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            animateSmokeParticle(smoke);
                        }
                    }, i * 300); // Stagger the animations
                }

                // Repeat the smoke animation every 1.2 seconds
                animationHandler.postDelayed(this, 1200);
            }
        });
    }

    private void animateSmokeParticle(final ImageView smoke) {
        // Reset position
        smoke.setTranslationX(0);
        smoke.setTranslationY(0);
        smoke.setScaleX(0.3f);
        smoke.setScaleY(0.3f);
        smoke.setAlpha(0f);

        // Fade in quickly
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(smoke, "alpha", 0f, 0.7f);
        fadeIn.setDuration(200);

        // Move left and up with some randomness
        float randomX = -80f - (float)(Math.random() * 40); // Random between -80 and -120
        float randomY = -20f - (float)(Math.random() * 20); // Random between -20 and -40

        ObjectAnimator moveX = ObjectAnimator.ofFloat(smoke, "translationX", 0f, randomX);
        moveX.setDuration(1500);
        moveX.setInterpolator(new DecelerateInterpolator());

        ObjectAnimator moveY = ObjectAnimator.ofFloat(smoke, "translationY", 0f, randomY);
        moveY.setDuration(1500);

        // Scale up as it moves
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(smoke, "scaleX", 0.3f, 1.8f);
        scaleX.setDuration(1500);

        ObjectAnimator scaleY = ObjectAnimator.ofFloat(smoke, "scaleY", 0.3f, 1.8f);
        scaleY.setDuration(1500);

        // Fade out
        ObjectAnimator fadeOut = ObjectAnimator.ofFloat(smoke, "alpha", 0.7f, 0f);
        fadeOut.setStartDelay(300);
        fadeOut.setDuration(1200);

        AnimatorSet smokeAnimation = new AnimatorSet();
        smokeAnimation.playTogether(fadeIn, moveX, moveY, scaleX, scaleY, fadeOut);
        smokeAnimation.start();
    }

    private void startTextAnimations(TextView title, TextView subtitle, TextView loadingText) {
        // Title animation - slide in from top with fade
        title.setAlpha(0f);
        title.setTranslationY(-50f);

        ObjectAnimator titleSlide = ObjectAnimator.ofFloat(title, "translationY", -50f, 0f);
        ObjectAnimator titleFade = ObjectAnimator.ofFloat(title, "alpha", 0f, 1f);
        titleSlide.setDuration(1000);
        titleFade.setDuration(1000);
        titleSlide.setStartDelay(500);
        titleFade.setStartDelay(500);
        titleSlide.setInterpolator(new OvershootInterpolator());

        // Add shine effect to title
        animateTextShine(title, 1500);

        // Subtitle animation - slide in from bottom with fade
        subtitle.setAlpha(0f);
        subtitle.setTranslationY(30f);

        ObjectAnimator subtitleSlide = ObjectAnimator.ofFloat(subtitle, "translationY", 30f, 0f);
        ObjectAnimator subtitleFade = ObjectAnimator.ofFloat(subtitle, "alpha", 0f, 0.8f);
        subtitleSlide.setDuration(1000);
        subtitleFade.setDuration(1000);
        subtitleSlide.setStartDelay(800);
        subtitleFade.setStartDelay(800);
        subtitleSlide.setInterpolator(new DecelerateInterpolator());

        // Loading text animations
        loadingText.setAlpha(0f);
        ObjectAnimator loadingFadeIn = ObjectAnimator.ofFloat(loadingText, "alpha", 0f, 0.6f);
        loadingFadeIn.setDuration(500);
        loadingFadeIn.setStartDelay(1200);

        // Pulsing animation for loading text
        ObjectAnimator loadingPulse = ObjectAnimator.ofFloat(loadingText, "alpha", 0.3f, 0.8f);
        loadingPulse.setDuration(800);
        loadingPulse.setRepeatCount(ValueAnimator.INFINITE);
        loadingPulse.setRepeatMode(ValueAnimator.REVERSE);
        loadingPulse.setStartDelay(1700);

        // Three dots animation for loading text
        animateLoadingDots(loadingText);

        // Start all text animations
        titleSlide.start();
        titleFade.start();
        subtitleSlide.start();
        subtitleFade.start();
        loadingFadeIn.start();
        loadingPulse.start();
    }

    private void animateTextShine(final TextView textView, long delay) {
        // Create a subtle shine effect by animating text scale
        animationHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                ObjectAnimator scaleX = ObjectAnimator.ofFloat(textView, "scaleX", 1f, 1.05f, 1f);
                ObjectAnimator scaleY = ObjectAnimator.ofFloat(textView, "scaleY", 1f, 1.05f, 1f);
                scaleX.setDuration(600);
                scaleY.setDuration(600);
                scaleX.setInterpolator(new AccelerateDecelerateInterpolator());
                scaleY.setInterpolator(new AccelerateDecelerateInterpolator());

                AnimatorSet shineSet = new AnimatorSet();
                shineSet.playTogether(scaleX, scaleY);
                shineSet.start();
            }
        }, delay);
    }

    private void animateLoadingDots(final TextView loadingText) {
        final String[] loadingStates = {"Loading", "Loading.", "Loading..", "Loading..."};
        final int[] index = {0};

        animationHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                loadingText.setText(loadingStates[index[0]]);
                index[0] = (index[0] + 1) % loadingStates.length;
                animationHandler.postDelayed(this, 400);
            }
        }, 1700); // Start after the loading text fades in
    }

    @Override
    public void onBackPressed() {
        // Disable back button during splash screen
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up animations
        if (mainAnimatorSet != null && mainAnimatorSet.isRunning()) {
            mainAnimatorSet.cancel();
        }
        animationHandler.removeCallbacksAndMessages(null);
    }
}