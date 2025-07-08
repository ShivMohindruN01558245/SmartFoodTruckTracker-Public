/*Full Name: Renz Jubran Abdul Baki, Shiv Mohindru, Arya Ketankumar Patel, Newkarin Rai
. student ID: n01556548, n01558245, n01540737, n01558307. Section Number: Group 3 */

package ca.streeteats.innovators.smartfoodtrucktracker.activities;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import ca.streeteats.innovators.smartfoodtrucktracker.R;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 7000; // 7 seconds total
    private static final int DRIVE_IN_DURATION = 1500; // Time to drive in (1.5 seconds)
    private static final int IDLE_DURATION = 4000; // Time to stay in middle (4 seconds)
    private static final int DRIVE_OUT_DURATION = 1500; // Time to drive out (1.5 seconds)

    private Handler animationHandler = new Handler();
    private List<ImageView> smokeParticles = new ArrayList<>();
    private float screenWidth;
    private boolean isExiting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Hide status bar for full screen experience
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.activity_splash);

        // Get screen width
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        screenWidth = displayMetrics.widthPixels;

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

        // Start the truck drive animation sequence
        startTruckDriveSequence(truckIcon);

        // Start text animations
        startTextAnimations(appTitle, subtitle, loadingText);
    }

    private void startTruckDriveSequence(final ImageView truckIcon) {
        // Position truck off-screen to the left (further away for longer travel)
        truckIcon.setTranslationX(-screenWidth * 0.6f);

        // Add slight tilt during movement
        truckIcon.setRotation(-2f); // Slight forward tilt while driving

        // Phase 1: Drive in from left (0-1500ms)
        ObjectAnimator driveIn = ObjectAnimator.ofFloat(truckIcon, "translationX",
                -screenWidth * 0.6f, 0f);
        driveIn.setDuration(DRIVE_IN_DURATION);
        driveIn.setInterpolator(new DecelerateInterpolator(1.5f)); // Smooth deceleration

        // Rotation animation - straighten up as truck stops
        ObjectAnimator rotateIn = ObjectAnimator.ofFloat(truckIcon, "rotation", -2f, 0f);
        rotateIn.setDuration(DRIVE_IN_DURATION);
        rotateIn.setInterpolator(new DecelerateInterpolator());

        // Start smoke during drive in
        driveIn.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animation) {
                startSmokeAnimation();
            }
        });

        // Phase 2: Idle in center with animations
        driveIn.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                startIdleAnimations(truckIcon);

                // Schedule drive out
                animationHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        startDriveOut(truckIcon);
                    }
                }, IDLE_DURATION);
            }
        });

        // Start both animations
        driveIn.start();
        rotateIn.start();
    }

    private void startIdleAnimations(ImageView truckIcon) {
        // Gentle bouncing animation while idling
        ObjectAnimator bounceY = ObjectAnimator.ofFloat(truckIcon, "translationY", 0f, -4f, 0f);
        bounceY.setDuration(800);
        bounceY.setRepeatCount(5); // Will bounce about 5 times during 4 second idle
        bounceY.setRepeatMode(ValueAnimator.REVERSE);
        bounceY.setInterpolator(new AccelerateDecelerateInterpolator());

        // Very subtle engine vibration (rotation)
        ObjectAnimator vibration = ObjectAnimator.ofFloat(truckIcon, "rotation", -0.2f, 0.2f);
        vibration.setDuration(120);
        vibration.setRepeatCount(ValueAnimator.INFINITE);
        vibration.setRepeatMode(ValueAnimator.REVERSE);

        // Slight forward/back movement while idling (like engine running)
        ObjectAnimator idleMove = ObjectAnimator.ofFloat(truckIcon, "translationX", 0f, 2f, 0f);
        idleMove.setDuration(500);
        idleMove.setRepeatCount(8); // More repetitions for 4 second idle
        idleMove.setRepeatMode(ValueAnimator.REVERSE);

        // Start all idle animations
        bounceY.start();
        vibration.start();
        idleMove.start();

        // Store vibration animator to stop it later
        truckIcon.setTag(vibration);
    }

    private void startDriveOut(final ImageView truckIcon) {
        isExiting = true;

        // Stop idle animations
        ObjectAnimator vibration = (ObjectAnimator) truckIcon.getTag();
        if (vibration != null) {
            vibration.cancel();
        }

        // Reset rotation for drive out
        truckIcon.animate().rotation(0f).setDuration(200).withEndAction(new Runnable() {
            @Override
            public void run() {
                // Phase 3: Drive out to the right
                // Add forward tilt as truck accelerates
                ObjectAnimator rotateOut = ObjectAnimator.ofFloat(truckIcon, "rotation", 0f, 2f);
                rotateOut.setDuration(DRIVE_OUT_DURATION);
                rotateOut.setInterpolator(new AccelerateInterpolator());

                ObjectAnimator driveOut = ObjectAnimator.ofFloat(truckIcon, "translationX",
                        0f, screenWidth * 0.6f);
                driveOut.setDuration(DRIVE_OUT_DURATION);
                driveOut.setInterpolator(new AccelerateInterpolator(1.5f)); // Smooth acceleration

                // Transition to main activity when truck exits
                driveOut.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                        startActivity(intent);
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    }
                });

                // Start both animations
                driveOut.start();
                rotateOut.start();
            }
        }).start();
    }

    private void startSmokeAnimation() {
        animationHandler.post(new Runnable() {
            @Override
            public void run() {
                if (!isExiting) {
                    for (int i = 0; i < smokeParticles.size(); i++) {
                        final ImageView smoke = smokeParticles.get(i);
                        animationHandler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                animateSmokeParticle(smoke);
                            }
                        }, i * 250); // Slightly more spacing between particles
                    }

                    // Continue smoke animation
                    animationHandler.postDelayed(this, 1000);
                }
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

        // Smoke animation - slower and more realistic
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(smoke, "alpha", 0f, 0.5f);
        fadeIn.setDuration(200);

        // Move left and up with more variation
        float randomX = -70f - (float)(Math.random() * 40);
        float randomY = -20f - (float)(Math.random() * 20);

        ObjectAnimator moveX = ObjectAnimator.ofFloat(smoke, "translationX", 0f, randomX);
        moveX.setDuration(1400);
        moveX.setInterpolator(new LinearInterpolator());

        ObjectAnimator moveY = ObjectAnimator.ofFloat(smoke, "translationY", 0f, randomY);
        moveY.setDuration(1400);
        moveY.setInterpolator(new DecelerateInterpolator());

        // Scale up more gradually
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(smoke, "scaleX", 0.3f, 1.6f);
        scaleX.setDuration(1400);

        ObjectAnimator scaleY = ObjectAnimator.ofFloat(smoke, "scaleY", 0.3f, 1.6f);
        scaleY.setDuration(1400);

        // Fade out slowly
        ObjectAnimator fadeOut = ObjectAnimator.ofFloat(smoke, "alpha", 0.5f, 0f);
        fadeOut.setStartDelay(300);
        fadeOut.setDuration(1100);

        AnimatorSet smokeAnimation = new AnimatorSet();
        smokeAnimation.playTogether(fadeIn, moveX, moveY, scaleX, scaleY, fadeOut);
        smokeAnimation.start();
    }

    private void startTextAnimations(TextView title, TextView subtitle, TextView loadingText) {
        // Title animation - fade in after truck arrives
        title.setAlpha(0f);
        title.setTranslationY(-30f);

        ObjectAnimator titleSlide = ObjectAnimator.ofFloat(title, "translationY", -30f, 0f);
        ObjectAnimator titleFade = ObjectAnimator.ofFloat(title, "alpha", 0f, 1f);
        titleSlide.setDuration(1000);
        titleFade.setDuration(1000);
        titleSlide.setStartDelay(DRIVE_IN_DURATION + 200); // Start after truck arrives (1700ms)
        titleFade.setStartDelay(DRIVE_IN_DURATION + 200);
        titleSlide.setInterpolator(new OvershootInterpolator(1.2f));

        // Subtitle animation
        subtitle.setAlpha(0f);
        subtitle.setTranslationY(20f);

        ObjectAnimator subtitleSlide = ObjectAnimator.ofFloat(subtitle, "translationY", 20f, 0f);
        ObjectAnimator subtitleFade = ObjectAnimator.ofFloat(subtitle, "alpha", 0f, 0.8f);
        subtitleSlide.setDuration(1000);
        subtitleFade.setDuration(1000);
        subtitleSlide.setStartDelay(DRIVE_IN_DURATION + 500); // 2000ms
        subtitleFade.setStartDelay(DRIVE_IN_DURATION + 500);
        subtitleSlide.setInterpolator(new DecelerateInterpolator());

        // Loading text - appears during idle phase
        loadingText.setAlpha(0f);
        ObjectAnimator loadingFadeIn = ObjectAnimator.ofFloat(loadingText, "alpha", 0f, 0.6f);
        loadingFadeIn.setDuration(500);
        loadingFadeIn.setStartDelay(DRIVE_IN_DURATION + 800); // 2300ms

        // Gentle pulsing animation
        ObjectAnimator loadingPulse = ObjectAnimator.ofFloat(loadingText, "alpha", 0.4f, 0.8f);
        loadingPulse.setDuration(800);
        loadingPulse.setRepeatCount(4); // Pulse more times during longer idle
        loadingPulse.setRepeatMode(ValueAnimator.REVERSE);
        loadingPulse.setStartDelay(DRIVE_IN_DURATION + 1300);

        // Animate loading dots
        animateLoadingDots(loadingText);

        // Fade out text just before truck drives away (at 5000ms, 500ms before truck leaves)
        animationHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                title.animate().alpha(0f).setDuration(500).start();
                subtitle.animate().alpha(0f).setDuration(500).start();
                loadingText.animate().alpha(0f).setDuration(500).start();
            }
        }, DRIVE_IN_DURATION + IDLE_DURATION - 500); // 5000ms

        // Start all text animations
        titleSlide.start();
        titleFade.start();
        subtitleSlide.start();
        subtitleFade.start();
        loadingFadeIn.start();
        loadingPulse.start();
    }

    private void animateLoadingDots(final TextView loadingText) {
        final String[] loadingStates = {"Loading", "Loading.", "Loading..", "Loading..."};
        final int[] index = {0};

        animationHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!isExiting) {
                    loadingText.setText(loadingStates[index[0]]);
                    index[0] = (index[0] + 1) % loadingStates.length;
                    animationHandler.postDelayed(this, 400);
                }
            }
        }, DRIVE_IN_DURATION + 1300);
    }

    @Override
    public void onBackPressed() {
        // Disable back button during splash screen
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        animationHandler.removeCallbacksAndMessages(null);
    }
}