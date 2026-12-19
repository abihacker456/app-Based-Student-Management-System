package com.example.studentmanagement.ui;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.SmsRepository;
import com.example.studentmanagement.model.Role;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.model.User;
import com.example.studentmanagement.service.AuthManager;

import java.util.ArrayList;
import java.util.List;

/** Admin-only screen for creating accounts and editing their roles. */
public class UserManagementActivity extends AppCompatActivity {

    private AuthManager auth;
    private SmsRepository repository;
    private UserAdapter adapter;
    private View emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = AuthManager.getInstance(this);
        if (!auth.canManageUsers()) {
            finish();
            return;
        }
        repository = SmsRepository.getInstance(this);
        setContentView(R.layout.activity_user_management);

        Toolbar toolbar = findViewById(R.id.users_toolbar);
        setSupportActionBar(toolbar);
        Drawable back = ContextCompat.getDrawable(this, R.drawable.ic_arrow_back);
        if (back != null) {
            back = back.mutate();
            DrawableCompat.setTint(back,
                    ContextCompat.getColor(this, R.color.text_on_primary));
            toolbar.setNavigationIcon(back);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        emptyView = findViewById(R.id.empty_users);
        RecyclerView list = findViewById(R.id.user_list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UserAdapter(this::showUserDialog);
        list.setAdapter(adapter);

        findViewById(R.id.add_user).setOnClickListener(v -> showUserDialog(null));
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            refresh();
        }
    }

    private void refresh() {
        List<User> users = auth.getUsers();
        adapter.setItems(users);
        emptyView.setVisibility(users.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showUserDialog(@Nullable User existing) {
        View form = getLayoutInflater().inflate(R.layout.dialog_user, null);
        EditText usernameField = form.findViewById(R.id.field_username);
        EditText nameField = form.findViewById(R.id.field_display_name);
        EditText passwordField = form.findViewById(R.id.field_password);
        Spinner roleSpinner = form.findViewById(R.id.role_spinner);
        Spinner studentSpinner = form.findViewById(R.id.linked_student_spinner);
        LinearLayout studentContainer = form.findViewById(R.id.linked_student_container);

        List<Student> students = repository.getStudents();

        // Role choices come straight from the Role enum.
        List<String> roleLabels = new ArrayList<>();
        for (Role role : Role.values()) {
            roleLabels.add(role.getLabel());
        }
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, roleLabels);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(roleAdapter);

        // Optional link from a student account to a student record.
        List<String> studentLabels = new ArrayList<>();
        studentLabels.add(getString(R.string.not_linked));
        for (Student student : students) {
            studentLabels.add(student.getId() + " - " + student.getName());
        }
        ArrayAdapter<String> studentAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, studentLabels);
        studentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        studentSpinner.setAdapter(studentAdapter);

        int studentSelection = 0;
        if (existing != null) {
            usernameField.setText(existing.getUsername());
            usernameField.setEnabled(false);
            nameField.setText(existing.getDisplayName());
            passwordField.setHint(R.string.new_password_optional);
            roleSpinner.setSelection(existing.getRole().ordinal());

            if (existing.getLinkedStudentId() != null) {
                for (int i = 0; i < students.size(); i++) {
                    if (students.get(i).getId().equals(existing.getLinkedStudentId())) {
                        studentSelection = i + 1;
                        break;
                    }
                }
            }
        } else {
            roleSpinner.setSelection(Role.STUDENT.ordinal());
        }
        studentSpinner.setSelection(studentSelection);

        roleSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                studentContainer.setVisibility(
                        Role.values()[position] == Role.STUDENT ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                studentContainer.setVisibility(View.GONE);
            }
        });
        studentContainer.setVisibility(
                Role.values()[roleSpinner.getSelectedItemPosition()] == Role.STUDENT
                        ? View.VISIBLE : View.GONE);

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(existing == null ? R.string.add_user : R.string.edit_user)
                .setView(form)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null);
        if (existing != null) {
            builder.setNeutralButton(R.string.delete, null);
        }
        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                try {
                    String username = existing == null
                            ? UiUtils.text(usernameField)
                            : existing.getUsername();
                    String displayName = UiUtils.text(nameField);
                    if (displayName.isEmpty()) {
                        throw new IllegalArgumentException("Display name cannot be empty.");
                    }
                    String password = passwordField.getText().toString();
                    Role role = Role.values()[roleSpinner.getSelectedItemPosition()];
                    String linkedStudentId = null;
                    if (role == Role.STUDENT && studentSpinner.getSelectedItemPosition() > 0) {
                        linkedStudentId = students.get(
                                studentSpinner.getSelectedItemPosition() - 1).getId();
                    }

                    if (existing == null) {
                        auth.addUser(username, displayName, role, linkedStudentId, password);
                    } else {
                        auth.updateUser(existing.getUsername(), displayName, role,
                                linkedStudentId);
                        if (!password.isEmpty()) {
                            auth.changePassword(existing.getUsername(), password);
                        }
                    }
                    Toast.makeText(this, R.string.user_saved, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    refresh();
                } catch (RuntimeException e) {
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });

            if (existing != null) {
                dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setTextColor(
                        ContextCompat.getColor(this, R.color.danger));
                dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
                    dialog.dismiss();
                    confirmDelete(existing);
                });
            }
        });
        dialog.show();
    }

    private void confirmDelete(User user) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_user)
                .setMessage(getString(R.string.delete_user_confirm,
                        user.getDisplayName() + " (@" + user.getUsername() + ")"))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    try {
                        auth.deleteUser(user.getUsername());
                        Toast.makeText(this, R.string.user_deleted, Toast.LENGTH_SHORT).show();
                        refresh();
                    } catch (RuntimeException e) {
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
