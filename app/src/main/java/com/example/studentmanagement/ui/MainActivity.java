package com.example.studentmanagement.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.studentmanagement.R;
import com.example.studentmanagement.service.AuthManager;

/** Hosts the four sections and the custom bottom navigation bar. */
public class MainActivity extends AppCompatActivity {
    private static final String STATE_TAB = "selected_tab";

    private static final int[] TAB_IDS = {
            R.id.tab_dashboard, R.id.tab_students, R.id.tab_courses, R.id.tab_grades
    };
    private static final int[] ICON_IDS = {
            R.id.nav_icon_dashboard, R.id.nav_icon_students,
            R.id.nav_icon_courses, R.id.nav_icon_grades
    };
    private static final int[] LABEL_IDS = {
            R.id.nav_label_dashboard, R.id.nav_label_students,
            R.id.nav_label_courses, R.id.nav_label_grades
    };
    private static final int[] TITLE_IDS = {
            R.string.tab_dashboard, R.string.tab_students,
            R.string.tab_courses, R.string.tab_grades
    };

    private final LinearLayout[] tabs = new LinearLayout[4];
    private final ImageView[] icons = new ImageView[4];
    private final TextView[] labels = new TextView[4];
    private AuthManager auth;
    private int selectedTab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = AuthManager.getInstance(this);
        if (!auth.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        for (int i = 0; i < 4; i++) {
            tabs[i] = findViewById(TAB_IDS[i]);
            icons[i] = findViewById(ICON_IDS[i]);
            labels[i] = findViewById(LABEL_IDS[i]);
            final int tab = i;
            tabs[i].setOnClickListener(v -> selectTab(tab));
        }

        // Students only see their own information, so the Students tab is hidden.
        if (auth.isStudent()) {
            tabs[1].setVisibility(View.GONE);
        }

        findViewById(R.id.settings_button).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        if (savedInstanceState == null) {
            selectTab(0);
        } else {
            selectedTab = savedInstanceState.getInt(STATE_TAB, 0);
            if (tabs[selectedTab].getVisibility() != View.VISIBLE) {
                selectedTab = 0;
            }
            updateTabUi();
        }
    }

    /** Switches the visible section. */
    public void selectTab(int tab) {
        selectTab(tab, false);
    }

    /**
     * Switches the visible section; when {@code openForm} is true the target
     * screen immediately opens its add form (or record sheet).
     */
    public void selectTab(int tab, boolean openForm) {
        if (tab == 1 && auth.isStudent()) {
            tab = 0;
        }
        selectedTab = tab;
        Fragment fragment;
        switch (tab) {
            case 1:
                fragment = openForm ? StudentsFragment.newInstance(true) : new StudentsFragment();
                break;
            case 2:
                fragment = openForm ? CoursesFragment.newInstance(true) : new CoursesFragment();
                break;
            case 3:
                fragment = openForm ? GradesFragment.newInstance(true) : new GradesFragment();
                break;
            default:
                fragment = new DashboardFragment();
                break;
        }
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragment_container, fragment)
                .commit();
        updateTabUi();
    }

    private void updateTabUi() {
        int active = ContextCompat.getColor(this, R.color.primary);
        int inactive = ContextCompat.getColor(this, R.color.text_secondary);
        for (int i = 0; i < 4; i++) {
            int color = i == selectedTab ? active : inactive;
            icons[i].setColorFilter(color);
            labels[i].setTextColor(color);
        }
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(TITLE_IDS[selectedTab]));
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TAB, selectedTab);
    }
}
