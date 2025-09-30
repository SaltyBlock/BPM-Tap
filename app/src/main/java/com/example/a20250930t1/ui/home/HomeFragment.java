package com.example.a20250930t1.ui.home;

import android.content.Context;
import android.graphics.Color;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.a20250930t1.R;
import com.example.a20250930t1.databinding.FragmentHomeBinding;
import com.example.a20250930t1.storage.BackgroundImageStore;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.MaterialColors;

import java.util.ArrayDeque;
import java.util.Deque;

public class HomeFragment extends Fragment {

    private static final int MAX_TAPS_TO_AVERAGE = 8;
    private static final long TAP_RESET_TIMEOUT_MS = 2_000L;

    private FragmentHomeBinding binding;
    private final Deque<Long> tapTimestamps = new ArrayDeque<>();
    private final OvershootInterpolator overshootInterpolator = new OvershootInterpolator();
    private Vibrator vibrator;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        MaterialButton tapButton = binding.tapButton;

        initVibrator(requireContext());

        tapButton.setOnClickListener(view -> handleTap());

        tapButton.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                triggerHapticFeedback(view);
                animateScale(view, 0.9f);
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                animateScale(view, 1f);
            }
            return false;
        });

        binding.bpmValue.setVisibility(View.GONE);
        applyBackground();

        return binding.getRoot();
    }

    private void animateScale(View view, float targetScale) {
        view.animate()
                .scaleX(targetScale)
                .scaleY(targetScale)
                .setDuration(140)
                .setInterpolator(overshootInterpolator)
                .start();
    }

    private void handleTap() {
        long now = SystemClock.elapsedRealtime();
        if (!tapTimestamps.isEmpty()) {
            long last = tapTimestamps.peekLast();
            if (now - last > TAP_RESET_TIMEOUT_MS) {
                tapTimestamps.clear();
            }
        }

        tapTimestamps.addLast(now);
        while (tapTimestamps.size() > MAX_TAPS_TO_AVERAGE) {
            tapTimestamps.removeFirst();
        }

        if (tapTimestamps.size() < 2) {
            binding.bpmValue.setVisibility(View.GONE);
            return;
        }

        double averageIntervalMs = computeAverageIntervalMs();
        if (averageIntervalMs <= 0) {
            return;
        }

        int bpm = (int) Math.round(60_000d / averageIntervalMs);
        binding.bpmValue.setText(getString(R.string.bpm_value, bpm));
        if (binding.bpmValue.getVisibility() != View.VISIBLE) {
            binding.bpmValue.setAlpha(0f);
            binding.bpmValue.setVisibility(View.VISIBLE);
            binding.bpmValue.animate().alpha(1f).setDuration(150).start();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        applyBackground();
    }

    private void applyBackground() {
        if (binding == null) {
            return;
        }
        int surfaceColor = MaterialColors.getColor(
                binding.homeRoot,
                com.google.android.material.R.attr.colorSurface,
                Color.TRANSPARENT);
        binding.homeRoot.setBackgroundColor(surfaceColor);

        Uri backgroundUri = BackgroundImageStore.get(requireContext());
        boolean blurEnabled = BackgroundImageStore.isBlurEnabled(requireContext());
        if (backgroundUri != null) {
            binding.backgroundImage.setVisibility(View.VISIBLE);
            binding.backgroundImage.setImageDrawable(null);
            try {
                binding.backgroundImage.setImageURI(backgroundUri);
                binding.homeRoot.setBackgroundColor(Color.TRANSPARENT);
                applyBlurEffect(blurEnabled);
            } catch (SecurityException | IllegalArgumentException ignored) {
                binding.backgroundImage.setVisibility(View.GONE);
                BackgroundImageStore.clear(requireContext());
            }
        } else {
            binding.backgroundImage.setImageDrawable(null);
            binding.backgroundImage.setVisibility(View.GONE);
            applyBlurEffect(false);
        }
    }

    private void applyBlurEffect(boolean enabled) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (enabled) {
                binding.backgroundImage.setRenderEffect(
                        RenderEffect.createBlurEffect(60f, 60f, Shader.TileMode.CLAMP));
            } else {
                binding.backgroundImage.setRenderEffect(null);
            }
        }
    }

    private double computeAverageIntervalMs() {
        if (tapTimestamps.size() < 2) {
            return -1;
        }
        Long previous = null;
        long total = 0;
        int count = 0;
        for (Long timestamp : tapTimestamps) {
            if (previous != null) {
                total += timestamp - previous;
                count++;
            }
            previous = timestamp;
        }
        return count == 0 ? -1 : (double) total / count;
    }

    private void initVibrator(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager manager = context.getSystemService(VibratorManager.class);
            if (manager != null) {
                vibrator = manager.getDefaultVibrator();
            }
        } else {
            vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        }
    }

    private void triggerHapticFeedback(@NonNull View view) {
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK));
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        } else {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        vibrator = null;
        tapTimestamps.clear();
    }
}
