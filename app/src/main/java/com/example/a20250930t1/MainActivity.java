package com.example.a20250930t1;

import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.a20250930t1.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AppBarConfiguration appBarConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        final View navHostView = findViewById(R.id.nav_host_fragment_activity_main);
        final BottomNavigationView navView = binding.navView;
        final MaterialToolbar topAppBar = binding.topAppBar;
        // Cache original paddings so we can extend them with runtime insets.
        final int navHostPaddingLeft = navHostView.getPaddingLeft();
        final int navHostPaddingTop = navHostView.getPaddingTop();
        final int navHostPaddingRight = navHostView.getPaddingRight();
        final int navHostPaddingBottom = navHostView.getPaddingBottom();
        final int navViewPaddingLeft = navView.getPaddingLeft();
        final int navViewPaddingTop = navView.getPaddingTop();
        final int navViewPaddingRight = navView.getPaddingRight();
        final int navViewPaddingBottom = navView.getPaddingBottom();
        final int topAppBarPaddingLeft = topAppBar.getPaddingLeft();
        final int topAppBarPaddingTop = topAppBar.getPaddingTop();
        final int topAppBarPaddingRight = topAppBar.getPaddingRight();
        final int topAppBarPaddingBottom = topAppBar.getPaddingBottom();

        // Spread status/navigation bar space across the nav host and bottom nav.
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

            topAppBar.setPadding(
                    topAppBarPaddingLeft + systemBars.left,
                    topAppBarPaddingTop + systemBars.top,
                    topAppBarPaddingRight + systemBars.right,
                    topAppBarPaddingBottom
            );

            navHostView.setPadding(
                    navHostPaddingLeft + systemBars.left,
                    navHostPaddingTop,
                    navHostPaddingRight + systemBars.right,
                    navHostPaddingBottom
            );

            navView.setPadding(
                    navViewPaddingLeft + systemBars.left,
                    navViewPaddingTop,
                    navViewPaddingRight + systemBars.right,
                    navViewPaddingBottom + systemBars.bottom
            );

            return windowInsets;
        });

        ViewCompat.requestApplyInsets(binding.getRoot());

        WindowInsetsControllerCompat insetsController = WindowCompat.getInsetsController(getWindow(), binding.getRoot());
        if (insetsController != null) {
            boolean isLightTheme = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    != Configuration.UI_MODE_NIGHT_YES;
            insetsController.setAppearanceLightStatusBars(isLightTheme);
            insetsController.setAppearanceLightNavigationBars(isLightTheme);
        }

        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.navigation_home, R.id.navigation_settings)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);
        NavigationUI.setupWithNavController(topAppBar, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.navView, navController);

        topAppBar.setTitle("");
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> topAppBar.setTitle(""));
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }

}
