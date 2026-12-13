package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.LayoutRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.color.MaterialColors;

import jp.ac.shibaura_it.dlab.ise.lims_android.R;

public abstract class HandheldActivity extends AppCompatActivity {
    @Override
    public void setContentView(@LayoutRes int layoutResId) {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        super.setContentView(layoutResId);

        ViewGroup content = findViewById(android.R.id.content);
        View screen = content.getChildAt(0);
        if (screen.getBackground() == null) {
            screen.setBackgroundResource(R.color.business_background);
        }
        content.setBackgroundColor(MaterialColors.getColor(content, androidx.appcompat.R.attr.colorPrimary));
        ViewCompat.setOnApplyWindowInsetsListener(content, (view, insets) -> {
            Insets safeArea = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(safeArea.left, safeArea.top, safeArea.right, safeArea.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(content);
    }
}
