package jp.ac.shibaura_it.dlab.ise.lims_android.network;

import com.google.gson.Gson;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class AssetMasterResponseTest {
    private final Gson gson = new Gson();

    @Test
    public void universityAssetNumberKeepsItsLabelFormatting() {
        AssetSetResponse result = gson.fromJson(
                "{\"master\":{\"university_asset_number\":\"000Ab-5\"}}", AssetSetResponse.class);

        assertEquals("000Ab-5", result.getMaster().getUniversityAssetNumber());
    }

    @Test
    public void universityAssetNumberIsOptional() {
        AssetSetResponse unregistered = gson.fromJson(
                "{\"master\":{\"university_asset_number\":null}}", AssetSetResponse.class);
        AssetSetResponse omitted = gson.fromJson("{\"master\":{}}", AssetSetResponse.class);

        assertNull(unregistered.getMaster().getUniversityAssetNumber());
        assertNull(omitted.getMaster().getUniversityAssetNumber());
    }
}
