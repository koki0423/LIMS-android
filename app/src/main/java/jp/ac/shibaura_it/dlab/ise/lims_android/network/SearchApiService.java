package jp.ac.shibaura_it.dlab.ise.lims_android.network;

import java.util.Map;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.QueryMap;

public interface SearchApiService {
    @GET("assets/search")
    Call<List<AssetSetResponse>> searchAssets(@QueryMap Map<String, String> queryMap);
}
