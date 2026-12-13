package jp.ac.shibaura_it.dlab.ise.lims_android.network;

import com.google.gson.annotations.SerializedName;

public class ReturnHistoryResponse {
    @SerializedName("items")
    private ReturnResponse[] items;
    @SerializedName("total")
    private int total;

    @SerializedName("next_offset")
    private int nextOffset;
}
