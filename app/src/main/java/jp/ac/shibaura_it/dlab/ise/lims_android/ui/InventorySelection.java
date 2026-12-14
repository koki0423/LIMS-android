package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import java.util.ArrayList;
import java.util.List;

import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetSetResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetStatusResponse;

final class InventorySelection {
    private InventorySelection() {}

    static String normalize(String raw) {
        String number = raw == null ? "" : raw.trim();
        // 連続した複数のスキャンを一つの番号として送信しない。
        return number.contains("\r") || number.contains("\n") ? "" : number;
    }

    static List<AssetSetResponse> matches(List<AssetSetResponse> rows, String number) {
        List<AssetSetResponse> matches = new ArrayList<>();
        if (rows == null || number.isEmpty()) return matches;
        for (AssetSetResponse row : rows) {
            if (row == null || row.getMaster() == null || row.getAsset() == null) continue;
            AssetResponse a = row.getAsset();
            if (a.getAssetId() > 0 && number.equalsIgnoreCase(row.getMaster().getManagementNumber())
                    && number.equalsIgnoreCase(a.getManagementNumber())) {
                matches.add(row);
            }
        }
        return matches;
    }

    static boolean editable(AssetResponse a) {
        return a.getQuantity() > 0 && AssetStatusResponse.isManual(a.getStatusId());
    }

    static boolean grouped(AssetSetResponse row) {
        return row.getAsset().getQuantity() > 1 || row.getMaster().getManagementCategoryId() == 2;
    }
}
