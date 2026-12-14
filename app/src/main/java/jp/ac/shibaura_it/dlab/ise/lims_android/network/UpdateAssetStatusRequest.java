package jp.ac.shibaura_it.dlab.ise.lims_android.network;

import com.google.gson.annotations.SerializedName;

public final class UpdateAssetStatusRequest {
    @SerializedName("status_id")
    private final int statusId;
    @SerializedName("expected_status_id")
    private final int expectedStatusId;
    @SerializedName("expected_quantity")
    private final int expectedQuantity;

    public UpdateAssetStatusRequest(int statusId, int expectedStatusId, int expectedQuantity) {
        this.statusId = statusId;
        this.expectedStatusId = expectedStatusId;
        this.expectedQuantity = expectedQuantity;
    }
}
