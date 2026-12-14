package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import java.util.List;

import jp.ac.shibaura_it.dlab.ise.lims_android.R;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetSetResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetStatusResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.InventoryApiService;
import jp.ac.shibaura_it.dlab.ise.lims_android.util.ApiClientFactory;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AssetDetailActivity extends HandheldActivity {
    private Call<List<AssetStatusResponse>> statusCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_asset_detail);
        findViewById(R.id.btnBackDetail).setOnClickListener(v -> finish());

        AssetSetResponse data = (AssetSetResponse) getIntent().getSerializableExtra("ASSET_DATA");
        if (data == null) {
            Toast.makeText(this, "データ取得エラー", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        View details = findViewById(R.id.assetDetails);
        AssetDetailBinder.bind(details, data, null);
        if (data.getAsset() != null) {
            loadStatusLabel(details, data.getAsset().getStatusId());
        }
    }

    // 備品の表示は待たせず、取得できた場合だけ棚卸と同じマスターの名称に更新する。
    private void loadStatusLabel(View details, int statusId) {
        try {
            statusCall = ApiClientFactory.createService(this, InventoryApiService.class).getStatuses();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return;
        }
        statusCall.enqueue(new Callback<List<AssetStatusResponse>>() {
            @Override
            public void onResponse(Call<List<AssetStatusResponse>> call, Response<List<AssetStatusResponse>> response) {
                if (!call.isCanceled() && !isFinishing() && !isDestroyed() && response.isSuccessful()) {
                    AssetDetailBinder.bindStatus(details.findViewById(R.id.tvDetailStatus), statusId, response.body());
                }
            }

            @Override
            public void onFailure(Call<List<AssetStatusResponse>> call, Throwable error) {
                // 通信できない場合や旧サーバーでは既定の名称を維持する。
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (statusCall != null) statusCall.cancel();
        super.onDestroy();
    }
}
