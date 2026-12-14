package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.core.view.ViewCompat;

import com.google.android.material.button.MaterialButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import jp.ac.shibaura_it.dlab.ise.lims_android.R;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetSetResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetStatusResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.InventoryApiService;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.UpdateAssetStatusRequest;
import jp.ac.shibaura_it.dlab.ise.lims_android.util.ApiClientFactory;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InventoryDetailActivity extends HandheldActivity {
    static final int REFRESH_STATUSES = RESULT_FIRST_USER;
    private static final String ROW = "row";
    private static final String STATUSES = "statuses";
    private static final String SELECTION = "selection";
    private static final String MANAGEMENT_EXPANDED = "management_expanded";
    private static final String RESCAN = "rescan";

    private final Map<Integer, MaterialButton> options = new LinkedHashMap<>();
    private ArrayList<AssetStatusResponse> statuses;
    private AssetSetResponse row;
    private int selection;
    private boolean rescan;
    private boolean managementExpanded;
    private Call<AssetResponse> pending;
    private View back;
    private View save;
    private TextView feedback;

    static Intent intent(Context context, AssetSetResponse row, ArrayList<AssetStatusResponse> statuses) {
        return new Intent(context, InventoryDetailActivity.class)
                .putExtra(ROW, row).putExtra(STATUSES, statuses);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_inventory_detail);
        row = (AssetSetResponse) (state == null ? getIntent().getSerializableExtra(ROW)
                : state.getSerializable(ROW));
        statuses = (ArrayList<AssetStatusResponse>) getIntent().getSerializableExtra(STATUSES);
        if (row == null || row.getAsset() == null || row.getMaster() == null || statuses == null) {
            finish();
            return;
        }
        selection = state == null ? row.getAsset().getStatusId() : state.getInt(SELECTION);
        findViewById(R.id.assetManagementHeading).setVisibility(View.GONE);
        MaterialButton managementToggle = findViewById(R.id.assetManagementToggle);
        managementToggle.setVisibility(View.VISIBLE);
        managementToggle.setOnClickListener(v -> setManagementExpanded(!managementExpanded));
        setManagementExpanded(state != null && state.getBoolean(MANAGEMENT_EXPANDED));

        back = findViewById(R.id.inventoryBack);
        save = findViewById(R.id.inventorySave);
        feedback = findViewById(R.id.inventoryFeedback);
        back.setOnClickListener(v -> finish());
        save.setOnClickListener(v -> save());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (pending == null) finish();
            }
        });

        GridLayout grid = findViewById(R.id.inventoryStatuses);
        for (AssetStatusResponse status : statuses) {
            int id = status.getStatusId();
            if (!status.isSelectable() || options.containsKey(id)) continue;
            MaterialButton button = (MaterialButton) getLayoutInflater()
                    .inflate(R.layout.inventory_status_option, grid, false);
            grid.addView(button);
            options.put(id, button);
            button.setOnClickListener(v -> {
                selection = id;
                feedback.setVisibility(View.GONE);
                refresh();
            });
        }
        bindAsset();
        if (state != null && state.getBoolean(RESCAN)) {
            requireRescan(R.string.inventory_unknown);
        } else if (!InventorySelection.editable(row.getAsset())) {
            showFeedback(getString(R.string.inventory_locked), R.color.business_text_secondary);
        } else if (options.isEmpty() || (options.size() == 1 && options.containsKey(selection))) {
            showFeedback(getString(R.string.inventory_no_options), R.color.business_text_secondary);
        }
        refresh();
    }

    private void setManagementExpanded(boolean expanded) {
        managementExpanded = expanded;
        findViewById(R.id.assetManagementCard).setVisibility(expanded ? View.VISIBLE : View.GONE);
        MaterialButton toggle = findViewById(R.id.assetManagementToggle);
        toggle.setIconResource(expanded ? R.drawable.ic_expand_less : R.drawable.ic_expand_more);
        ViewCompat.setStateDescription(toggle, getString(expanded
                ? R.string.inventory_management_expanded : R.string.inventory_management_collapsed));
    }

    private void bindAsset() {
        AssetDetailBinder.bind(findViewById(R.id.assetDetails), row, statuses);
        AssetResponse a = row.getAsset();
        // トグルで選択した変更先と区別し、保存が成功するまで現在の状態を維持する。
        AssetDetailBinder.bindStatus(findViewById(R.id.inventoryCurrentStatus), a.getStatusId(), statuses);
        TextView group = findViewById(R.id.inventoryGroupNotice);
        group.setVisibility(InventorySelection.grouped(row) && InventorySelection.editable(a)
                ? View.VISIBLE : View.GONE);
        group.setText(getString(R.string.inventory_group, a.getQuantity()));
    }

    private void refresh() {
        boolean editable = !rescan && pending == null && InventorySelection.editable(row.getAsset());
        for (Map.Entry<Integer, MaterialButton> entry : options.entrySet()) {
            int id = entry.getKey();
            MaterialButton button = entry.getValue();
            String label = AssetStatusResponse.label(statuses, id);
            button.setChecked(id == selection);
            button.setText(id == selection ? getString(R.string.inventory_selected, label) : label);
            button.setEnabled(editable);
        }
        back.setEnabled(pending == null);
        save.setEnabled(editable && options.containsKey(selection) && selection != row.getAsset().getStatusId());
    }

    private void showFeedback(String text, int color) {
        feedback.setText(text);
        feedback.setTextColor(getColor(color));
        feedback.setVisibility(View.VISIBLE);
    }

    private void requireRescan(int message) {
        requireRescan(getString(message));
    }

    private void requireRescan(String message) {
        rescan = true;
        setResult(REFRESH_STATUSES);
        showFeedback(message, R.color.business_error);
    }

    private String conflictMessage(Response<AssetResponse> response) {
        String fallback = getString(R.string.inventory_stale);
        if (response.errorBody() == null) return fallback;
        try {
            return new JSONObject(response.errorBody().string())
                    .getJSONObject("error").optString("message", fallback);
        } catch (IOException | JSONException e) {
            return fallback;
        }
    }

    private void save() {
        if (!save.isEnabled() || pending != null) return;
        AssetResponse a = row.getAsset();
        UpdateAssetStatusRequest request = new UpdateAssetStatusRequest(
                selection, a.getStatusId(), a.getQuantity());
        try {
            pending = ApiClientFactory.createService(this, InventoryApiService.class)
                    .updateStatus(a.getAssetId(), request);
        } catch (IllegalStateException | IllegalArgumentException e) {
            showFeedback(getString(R.string.inventory_url_error), R.color.business_error);
            return;
        }
        showFeedback(getString(R.string.inventory_saving), R.color.business_text_secondary);
        refresh();
        pending.enqueue(new Callback<AssetResponse>() {
            @Override
            public void onResponse(Call<AssetResponse> call, Response<AssetResponse> response) {
                if (call.isCanceled() || isDestroyed()) return;
                pending = null;
                AssetResponse saved = response.body();
                if (response.isSuccessful() && saved != null && saved.getAssetId() == a.getAssetId()
                        && saved.getStatusId() == selection) {
                    row = new AssetSetResponse(row.getMaster(), saved);
                    bindAsset();
                    showFeedback(getString(R.string.inventory_saved,
                            AssetStatusResponse.label(statuses, selection)), R.color.business_success);
                } else if (response.code() == 409) {
                    requireRescan(conflictMessage(response));
                } else if (response.code() == 404) {
                    requireRescan(R.string.inventory_stale);
                } else if (response.isSuccessful() || response.code() >= 500) {
                    requireRescan(R.string.inventory_unknown);
                } else {
                    showFeedback(getString(R.string.inventory_save_error), R.color.business_error);
                }
                refresh();
            }

            @Override
            public void onFailure(Call<AssetResponse> call, Throwable error) {
                if (call.isCanceled() || isDestroyed()) return;
                pending = null;
                // 応答が途切れた場合、サーバー側では更新済みの可能性がある。
                requireRescan(R.string.inventory_unknown);
                refresh();
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putSerializable(ROW, row);
        state.putInt(SELECTION, selection);
        state.putBoolean(MANAGEMENT_EXPANDED, managementExpanded);
        state.putBoolean(RESCAN, rescan || pending != null);
    }

    @Override
    protected void onDestroy() {
        if (pending != null) pending.cancel();
        super.onDestroy();
    }
}
