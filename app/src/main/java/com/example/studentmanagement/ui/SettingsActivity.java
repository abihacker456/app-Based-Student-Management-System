package com.example.studentmanagement.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.SmsRepository;
import com.example.studentmanagement.model.User;
import com.example.studentmanagement.service.AuthManager;

/** Account, appearance, local data and about information. */
public class SettingsActivity extends AppCompatActivity {

    private AuthManager auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        auth = AuthManager.getInstance(this);

        Toolbar toolbar = findViewById(R.id.settings_toolbar);
        setSupportActionBar(toolbar);
        Drawable back = ContextCompat.getDrawable(this, R.drawable.ic_arrow_back);
        if (back != null) {
            back = back.mutate();
            DrawableCompat.setTint(back,
                    ContextCompat.getColor(this, R.color.text_on_primary));
            toolbar.setNavigationIcon(back);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        bindAccount();
        bindTheme();
        bindDataActions();
        bindSignOut();
        bindUserManagement();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (auth != null) {
            bindAccount();
        }
    }

    private void bindAccount() {
        User user = auth.getCurrentUser();
        if (user == null) {
            return;
        }
        TextView avatar = findViewById(R.id.settings_avatar);
        avatar.setText(UiUtils.initials(user.getDisplayName()));
        avatar.setBackgroundTintList(ColorStateList.valueOf(
                UiUtils.avatarColor(this, user.getUsername())));
        ((TextView) findViewById(R.id.settings_user_name)).setText(user.getDisplayName());
        ((TextView) findViewById(R.id.settings_user_role)).setText(
                user.getRole().getLabel() + " · @" + user.getUsername());
    }

    private void bindTheme() {
        RadioGroup themeGroup = findViewById(R.id.theme_group);
        int mode = getSharedPreferences(SmsRepository.PREFS_NAME, MODE_PRIVATE)
                .getInt(SmsRepository.KEY_THEME_MODE,
                        AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        int checkedId;
        if (mode == AppCompatDelegate.MODE_NIGHT_NO) {
            checkedId = R.id.theme_light;
        } else if (mode == AppCompatDelegate.MODE_NIGHT_YES) {
            checkedId = R.id.theme_dark;
        } else {
            checkedId = R.id.theme_system;
        }
        ((RadioButton) findViewById(checkedId)).setChecked(true);

        themeGroup.setOnCheckedChangeListener((group, id) -> {
            int newMode;
            if (id == R.id.theme_light) {
                newMode = AppCompatDelegate.MODE_NIGHT_NO;
            } else if (id == R.id.theme_dark) {
                newMode = AppCompatDelegate.MODE_NIGHT_YES;
            } else {
                newMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            }
            getSharedPreferences(SmsRepository.PREFS_NAME, MODE_PRIVATE)
                    .edit()
                    .putInt(SmsRepository.KEY_THEME_MODE, newMode)
                    .apply();
            AppCompatDelegate.setDefaultNightMode(newMode);
        });
    }

    private void bindDataActions() {
        final SmsRepository repository = SmsRepository.getInstance(this);

        // Only administrators may replace or wipe the records.
        int visibility = auth.canResetData() ? View.VISIBLE : View.GONE;
        findViewById(R.id.data_header).setVisibility(visibility);
        findViewById(R.id.data_card).setVisibility(visibility);

        findViewById(R.id.action_sample_data).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.load_sample_data)
                        .setMessage(R.string.load_sample_confirm)
                        .setPositiveButton(R.string.confirm, (dialog, which) -> {
                            repository.replaceWithSampleData();
                            Toast.makeText(this, R.string.sample_data_loaded,
                                    Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton(R.string.cancel, null)
                        .show());

        findViewById(R.id.action_clear_data).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.clear_all_data)
                        .setMessage(R.string.clear_data_confirm)
                        .setPositiveButton(R.string.delete, (dialog, which) -> {
                            repository.clearAllData();
                            Toast.makeText(this, R.string.data_cleared,
                                    Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton(R.string.cancel, null)
                        .show());
    }

    private void bindSignOut() {
        findViewById(R.id.action_sign_out).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.sign_out)
                        .setMessage(R.string.sign_out_confirm)
                        .setPositiveButton(R.string.sign_out, (dialog, which) -> {
                            auth.logout();
                            Intent intent = new Intent(this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        })
                        .setNegativeButton(R.string.cancel, null)
                        .show());
    }

    private void bindUserManagement() {
        View manageUsers = findViewById(R.id.action_manage_users);
        manageUsers.setVisibility(auth.canManageUsers() ? View.VISIBLE : View.GONE);
        manageUsers.setOnClickListener(v ->
                startActivity(new Intent(this, UserManagementActivity.class)));
    }
}
