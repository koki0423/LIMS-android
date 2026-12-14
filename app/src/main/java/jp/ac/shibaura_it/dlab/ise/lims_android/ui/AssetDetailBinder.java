package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.IdRes;

import java.util.List;

import jp.ac.shibaura_it.dlab.ise.lims_android.R;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetMasterResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetSetResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetStatusResponse;

/** 検索・棚卸で共用する基本情報と詳細情報。状態は保存済みの値を表示する。 */
final class AssetDetailBinder {
    private AssetDetailBinder() {}

    static void bind(View root, AssetSetResponse row, List<AssetStatusResponse> statuses) {
        AssetMasterResponse master = row.getMaster();
        AssetResponse asset = row.getAsset();
        String missing = root.getResources().getString(R.string.asset_detail_number_missing);

        set(root, R.id.tvDetailName, master == null ? null : master.getName());
        set(root, R.id.tvDetailManufacturer, master == null ? null : master.getManufacturer());
        set(root, R.id.tvDetailModel, master == null ? null : master.getModel());
        set(root, R.id.tvDetailMngNum, asset == null ? null : asset.getManagementNumber());
        set(root, R.id.tvDetailUniversityAssetNumber,
                value(master == null ? null : master.getUniversityAssetNumber(), missing));
        set(root, R.id.tvDetailQuantity, asset == null ? null : String.valueOf(asset.getQuantity()));
        set(root, R.id.tvDetailLocation, asset == null ? null : location(asset));
        set(root, R.id.tvDetailSerial, value(asset == null ? null : asset.getSerial(), missing));
        set(root, R.id.tvDetailNotes, asset == null ? null : asset.getNotes());

        if (asset != null) {
            bindStatus(root.findViewById(R.id.tvDetailStatus), asset.getStatusId(), statuses);
        } else {
            set(root, R.id.tvDetailStatus, null);
        }
    }

    static void bindStatus(TextView status, int statusId, List<AssetStatusResponse> statuses) {
        status.setText(AssetStatusResponse.label(statuses, statusId));
        status.setBackgroundResource(statusColor(statusId));
    }

    @ColorRes
    static int statusColor(int statusId) {
        switch (statusId) {
            case 1: return R.color.asset_status_normal;
            case 2:
            case 3:
            case 6: return R.color.asset_status_unavailable;
            case 4: return R.color.asset_status_lent;
            case 5: return R.color.asset_status_disposed;
            default: return R.color.white;
        }
    }

    private static void set(View root, @IdRes int id, String text) {
        TextView field = root.findViewById(id);
        field.setText(value(text, "-"));
    }

    static String value(String text, String fallback) {
        return text == null || text.trim().isEmpty() ? fallback : text;
    }

    static String location(AssetResponse asset) {
        return value(asset.getLocation(), value(asset.getDefaultLocation(), "-"));
    }
}
