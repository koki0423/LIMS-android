package jp.ac.shibaura_it.dlab.ise.lims_android.network;

import com.google.gson.annotations.SerializedName;

import java.util.Date;

public class ReturnResponse {
    @SerializedName("return_id")
    private long returnId;

    @SerializedName("return_ulid")
    private String returnUlid;

    @SerializedName("lend_id")
    private long lendId;

    @SerializedName("management_number")
    private String managementNumber;

    @SerializedName("asset_name")
    private String assetName;

    @SerializedName("borrower_id")
    private String borrowerId;

    @SerializedName("lent_at")
    private Date lentAt;

    @SerializedName("quantity")
    private int quantity;

    @SerializedName("processed_by_id")
    private String processedById;

    @SerializedName("returned_at")
    private Date returnedAt;

    @SerializedName("note")
    private String note;

    // Getter
    public String getReturnUlid() { return returnUlid; }
    public long getLendId() { return lendId; }
    public String getManagementNumber() { return managementNumber; }
    public String getAssetName() { return assetName; }
    public String getBorrowerId() { return borrowerId; }
    public Date getLentAt() { return lentAt; }
    public int getQuantity() { return quantity; }
    public Date getReturnedAt() { return returnedAt; }
    public String getProcessedById() { return processedById; }
    public String getNote() { return note; }

    public String getReturnKey() {
        String ulid = returnUlid == null ? "" : returnUlid.trim();
        if (!ulid.isEmpty()) {
            return ulid;
        }
        return returnId > 0 ? Long.toString(returnId) : null;
    }
}
