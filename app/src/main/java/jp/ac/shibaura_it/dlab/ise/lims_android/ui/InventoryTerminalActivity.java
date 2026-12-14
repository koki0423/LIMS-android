package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import jp.ac.shibaura_it.dlab.ise.lims_android.R;

public class InventoryTerminalActivity extends InventoryScanActivity {
    private EditText input;
    private View search;

    @Override
    protected int readerLayout() {
        return R.layout.inventory_terminal;
    }

    @Override
    protected void setupReader() {
        input = findViewById(R.id.inventoryScanInput);
        search = findViewById(R.id.inventorySearch);
        input.setShowSoftInputOnFocus(false);
        input.setOnClickListener(v -> getSystemService(InputMethodManager.class)
                .showSoftInput(input, InputMethodManager.SHOW_IMPLICIT));
        input.setOnEditorActionListener((v, action, event) -> {
            if (event != null) return handleEnter(event);
            if (action == EditorInfo.IME_ACTION_SEARCH || action == EditorInfo.IME_ACTION_DONE
                    || action == EditorInfo.IME_ACTION_GO) {
                submit(v.getText().toString());
                return true;
            }
            return false;
        });
        input.setOnKeyListener((v, keyCode, event) -> handleEnter(event));
        // キーイベントを送らず、文字列末尾に CR / LF を付ける機種にも対応。
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String value = s.toString();
                if (value.endsWith("\r") || value.endsWith("\n")) {
                    submit(value);
                }
            }
        });
        search.setOnClickListener(v -> submit(input.getText().toString()));
        enableReader(false);
    }

    private boolean handleEnter(KeyEvent event) {
        if (event.getKeyCode() != KeyEvent.KEYCODE_ENTER
                && event.getKeyCode() != KeyEvent.KEYCODE_NUMPAD_ENTER) return false;
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            submit(input.getText().toString());
        }
        return true;
    }

    @Override
    protected void enableReader(boolean enabled) {
        input.setEnabled(enabled);
        search.setEnabled(enabled);
        if (enabled) {
            input.requestFocus();
            input.selectAll();
        }
    }

    @Override
    protected void resetReader() {
        input.setText("");
    }
}
