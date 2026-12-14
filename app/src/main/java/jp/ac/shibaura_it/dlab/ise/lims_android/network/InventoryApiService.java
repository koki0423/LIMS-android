package jp.ac.shibaura_it.dlab.ise.lims_android.network;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface InventoryApiService {
    @GET("asset-statuses")
    Call<List<AssetStatusResponse>> getStatuses();

    @PUT("assets/{asset_id}")
    Call<AssetResponse> updateStatus(@Path("asset_id") long assetId, @Body UpdateAssetStatusRequest request);
}
