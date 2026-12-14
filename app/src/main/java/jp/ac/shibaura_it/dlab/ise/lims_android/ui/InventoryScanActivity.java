package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewStub;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jp.ac.shibaura_it.dlab.ise.lims_android.R;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetSetResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetStatusResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.InventoryApiService;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.SearchApiService;
import jp.ac.shibaura_it.dlab.ise.lims_android.util.ApiClientFactory;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

abstract class InventoryScanActivity extends HandheldActivity {
    private final ArrayList<AssetStatusResponse> statuses = new ArrayList<>();
    private SearchApiService searchApi;
    private Call<?> pending;
    private TextView message;
    private View retry;
    private AlertDialog chooser;
    private boolean reading;
    private boolean resumed;
    private boolean showingDetail;

    private final ActivityResultLauncher<Intent> detail = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                showingDetail = false;
                resetReader();
                if (result.getResultCode() == InventoryDetailActivity.REFRESH_STATUSES) {
                    loadStatuses();
                } else {
                    ready();
                }
            });

    protected abstract int readerLayout();
    protected abstract void setupReader();
    protected abstract void enableReader(boolean enabled);
    protected void resetReader() {}

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_inventory_scan);
        message = findViewById(R.id.inventoryMessage);
        retry = findViewById(R.id.inventoryRetry);
        findViewById(R.id.inventoryBack).setOnClickListener(v -> finish());
        ViewStub stub = findViewById(R.id.inventoryReader);
        stub.setLayoutResource(readerLayout());
        stub.inflate();
        setupReader();
        loadStatuses();
    }

    private void loadStatuses() {
        if (pending != null) return;
        statuses.clear();
        showMessage(R.string.inventory_loading, false);
        InventoryApiService api;
        try {
            api = ApiClientFactory.createService(this, InventoryApiService.class);
            searchApi = ApiClientFactory.createService(this, SearchApiService.class);
        } catch (IllegalArgumentException | IllegalStateException e) {
            showMessage(R.string.inventory_url_error, true);
            return;
        }
        Call<List<AssetStatusResponse>> call = api.getStatuses();
        pending = call;
        call.enqueue(new Callback<List<AssetStatusResponse>>() {
            @Override
            public void onResponse(Call<List<AssetStatusResponse>> call, Response<List<AssetStatusResponse>> response) {
                if (!complete(call)) return;
                if (response.isSuccessful() && response.body() != null) {
                    for (AssetStatusResponse status : response.body()) {
                        if (status != null) statuses.add(status);
                    }
                }
                if (statuses.isEmpty()) {
                    statusError(response.code());
                } else {
                    ready();
                }
            }

            @Override
            public void onFailure(Call<List<AssetStatusResponse>> call, Throwable error) {
                if (complete(call)) statusError(0);
            }
        });
    }

    private boolean complete(Call<?> call) {
        if (pending != call || isFinishing() || isDestroyed()) return false;
        pending = null;
        return true;
    }

    private void statusError(int code) {
        showMessage(code == 404 ? R.string.inventory_server_old : R.string.inventory_status_error, true);
        showRetry(this::loadStatuses);
    }

    protected void showMessage(int text, boolean error) {
        message.setText(text);
        message.setTextColor(getColor(error ? R.color.business_error : R.color.business_text_primary));
        retry.setVisibility(View.GONE);
    }

    protected void showRetry(Runnable action) {
        retry.setVisibility(View.VISIBLE);
        retry.setOnClickListener(v -> action.run());
    }

    protected void ready() {
        showMessage(R.string.inventory_scan_prompt, false);
        refreshReader();
    }

    protected boolean isReading() {
        return reading;
    }

    private void refreshReader() {
        boolean enabled = resumed && !statuses.isEmpty() && pending == null
                && chooser == null && !showingDetail;
        if (enabled != reading) {
            reading = enabled;
            enableReader(enabled);
        }
    }

    protected void submit(String raw) {
        if (!reading) return;
        String number = InventorySelection.normalize(raw);
        if (number.isEmpty()) {
            showMessage(R.string.inventory_bad_number, true);
            return;
        }
        showMessage(R.string.inventory_searching, false);
        Call<List<AssetSetResponse>> call = searchApi.searchAssets(
                Collections.singletonMap("management_number", number));
        pending = call;
        refreshReader();
        call.enqueue(new Callback<List<AssetSetResponse>>() {
            @Override
            public void onResponse(Call<List<AssetSetResponse>> call, Response<List<AssetSetResponse>> response) {
                if (!complete(call)) return;
                if (!response.isSuccessful()) {
                    lookupError(response.code() == 404 ? R.string.inventory_missing : R.string.inventory_search_error, number);
                    return;
                }
                List<AssetSetResponse> matches = InventorySelection.matches(response.body(), number);
                if (matches.isEmpty()) {
                    lookupError(R.string.inventory_missing, number);
                } else if (matches.size() == 1) {
                    open(matches.get(0));
                } else {
                    choose(matches);
                }
            }

            @Override
            public void onFailure(Call<List<AssetSetResponse>> call, Throwable error) {
                if (complete(call)) lookupError(R.string.inventory_search_error, number);
            }
        });
    }

    private void lookupError(int text, String number) {
        showMessage(text, true);
        refreshReader();
        if (text == R.string.inventory_search_error) showRetry(() -> submit(number));
    }

    private void choose(List<AssetSetResponse> matches) {
        String[] labels = new String[matches.size()];
        String missing = getString(R.string.asset_detail_number_missing);
        for (int i = 0; i < matches.size(); i++) {
            AssetResponse a = matches.get(i).getAsset();
            labels[i] = getString(R.string.inventory_choice, a.getAssetId(),
                    AssetDetailBinder.value(a.getSerial(), missing), AssetDetailBinder.location(a),
                    a.getQuantity(), AssetStatusResponse.label(statuses, a.getStatusId()));
        }
        chooser = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.inventory_choose, matches.get(0).getMaster().getName()))
                .setItems(labels, (dialog, index) -> open(matches.get(index)))
                .setNegativeButton(android.R.string.cancel, null)
                .setOnDismissListener(dialog -> {
                    chooser = null;
                    if (!showingDetail && !isDestroyed() && !isFinishing()) ready();
                }).show();
    }

    private void open(AssetSetResponse row) {
        showingDetail = true;
        detail.launch(InventoryDetailActivity.intent(this, row, statuses));
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        refreshReader();
    }

    @Override
    protected void onPause() {
        resumed = false;
        refreshReader();
        // バックグラウンドで検索が完了しても別画面を開かない。
        if (pending != null && !statuses.isEmpty()) {
            pending.cancel();
            pending = null;
            ready();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (pending != null) pending.cancel();
        if (chooser != null) chooser.dismiss();
        super.onDestroy();
    }
}
