package com.example.a20250930t1.ui.settings;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.widget.CompoundButton;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.a20250930t1.R;
import com.example.a20250930t1.databinding.FragmentSettingsBinding;
import com.example.a20250930t1.storage.BackgroundImageStore;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private ActivityResultLauncher<PickVisualMediaRequest> pickImageLauncher;
    private CompoundButton.OnCheckedChangeListener blurSwitchListener;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.PickVisualMedia(),
                uri -> {
                    if (uri != null) {
                        persistUriPermission(requireContext(), uri);
                        BackgroundImageStore.save(requireContext(), uri);
                        updatePreview();
                        Toast.makeText(requireContext(), getString(R.string.settings_background_updated), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);

        binding.pickBackgroundButton.setOnClickListener(v -> launchPicker());
        binding.clearBackgroundButton.setOnClickListener(v -> {
            BackgroundImageStore.clear(requireContext());
            updatePreview();
            Toast.makeText(requireContext(), getString(R.string.settings_background_removed), Toast.LENGTH_SHORT).show();
        });

        blurSwitchListener = (buttonView, isChecked) -> {
            BackgroundImageStore.setBlurEnabled(requireContext(), isChecked);
            updatePreview();
        };

        boolean blurEnabled = BackgroundImageStore.isBlurEnabled(requireContext());
        binding.blurSwitch.setOnCheckedChangeListener(null);
        binding.blurSwitch.setChecked(blurEnabled);
        binding.blurSwitch.setOnCheckedChangeListener(blurSwitchListener);

        updatePreview();
        return binding.getRoot();
    }

    private void launchPicker() {
        PickVisualMediaRequest request = new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build();
        pickImageLauncher.launch(request);
    }

    private void updatePreview() {
        if (binding == null) {
            return;
        }
        Uri uri = BackgroundImageStore.get(requireContext());
        if (uri != null) {
            binding.backgroundPreview.setImageURI(uri);
            binding.backgroundPreview.setVisibility(View.VISIBLE);
            binding.clearBackgroundButton.setVisibility(View.VISIBLE);
        } else {
            binding.backgroundPreview.setImageDrawable(null);
            binding.backgroundPreview.setVisibility(View.GONE);
            binding.clearBackgroundButton.setVisibility(View.GONE);
        }

        boolean blurEnabled = BackgroundImageStore.isBlurEnabled(requireContext());
        binding.blurSwitch.setOnCheckedChangeListener(null);
        binding.blurSwitch.setChecked(blurEnabled);
        binding.blurSwitch.setOnCheckedChangeListener(blurSwitchListener);
        applyBlurEffect(binding.backgroundPreview, blurEnabled);
    }

    private void persistUriPermission(@NonNull Context context, @NonNull Uri uri) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            try {
                context.getContentResolver().takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException ignored) {
                // Photo picker may not allow persisting permissions; ignore if it fails.
            }
        }
    }

    private void applyBlurEffect(@NonNull View view, boolean enabled) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (enabled) {
                view.setRenderEffect(RenderEffect.createBlurEffect(40f, 40f, Shader.TileMode.CLAMP));
            } else {
                view.setRenderEffect(null);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
