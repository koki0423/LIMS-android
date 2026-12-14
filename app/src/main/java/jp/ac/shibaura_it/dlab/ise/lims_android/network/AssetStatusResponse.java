package jp.ac.shibaura_it.dlab.ise.lims_android.network;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class AssetStatusResponse implements Serializable {
    @SerializedName("status_id")
    private int statusId;
    @SerializedName("status_name")
    private String statusName;
    @SerializedName("is_disabled")
    private boolean disabled;

    public int getStatusId() { return statusId; }
    public String getStatusName() { return statusName; }
    public boolean isDisabled() { return disabled; }

    public static boolean isManual(int id) {
        return id == 1 || id == 2 || id == 3 || id == 6;
    }

    public boolean isSelectable() {
        return !disabled && isManual(statusId) && statusName != null && !statusName.trim().isEmpty();
    }

    // 旧サーバーでも検索詳細の表示は維持する。選択肢は必ずサーバーの一覧を使う。
    public static String label(List<AssetStatusResponse> statuses, int id) {
        if (statuses != null) {
            for (AssetStatusResponse status : statuses) {
                if (status != null && status.statusId == id && status.statusName != null
                        && !status.statusName.trim().isEmpty()) {
                    return status.statusName;
                }
            }
        }
        switch (id) {
            case 1: return "利用可";
            case 2: return "故障";
            case 3: return "修理中";
            case 4: return "貸出中";
            case 5: return "廃棄済み";
            case 6: return "紛失";
            default: return "不明 (" + id + ")";
        }
    }
}
