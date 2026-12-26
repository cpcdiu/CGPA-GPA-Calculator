package com.example.diugpacalculator.utils;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import androidx.appcompat.app.AlertDialog;

import com.example.diugpacalculator.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public final class Dialogs {

    public interface NameListener {
        void onName(String name);
    }

    private Dialogs() {
    }

    /** Asks before deleting anything. */
    public static void confirm(Context context, int title, int message, int action,
                               Runnable onConfirm) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(action, (dialog, which) -> onConfirm.run())
                .show();
    }

    /** Used both to create a semester (currentName = null) and to rename one. */
    public static void semesterName(Context context, String currentName, NameListener listener) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_semester, null);
        TextInputLayout layout = view.findViewById(R.id.layoutSemesterName);
        TextInputEditText input = view.findViewById(R.id.inputSemesterName);
        input.setText(currentName);

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(currentName == null ? R.string.new_semester : R.string.edit_semester)
                .setView(view)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, null)
                .create();
        dialog.show();

        // Set after show() so the dialog stays open when the name is invalid.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button -> {
            String name = input.getText() == null ? "" : input.getText().toString().trim();
            if (name.isEmpty()) {
                layout.setError(context.getString(R.string.error_semester_name));
                return;
            }
            listener.onName(name);
            dialog.dismiss();
        });
    }
}
