package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import static org.junit.Assert.assertEquals;

import com.google.gson.Gson;

import org.junit.Test;

import jp.ac.shibaura_it.dlab.ise.lims_android.R;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetSetResponse;

public class AssetDetailBinderTest {
    private final Gson gson = new Gson();

    @Test
    public void detailsShowSerialAndUniversityNumberWithoutLosingLeadingZeros() {
        AssetSetResponse row = gson.fromJson(
                "{\"master\":{\"university_asset_number\":\"00012345\"},"
                        + "\"asset\":{\"serial\":\"00-SN-0004\"}}", AssetSetResponse.class);
        assertEquals("00-SN-0004", AssetDetailBinder.value(row.getAsset().getSerial(), "登録なし"));
        assertEquals("00012345", AssetDetailBinder.value(row.getMaster().getUniversityAssetNumber(), "登録なし"));
    }

    @Test
    public void missingDetailNumbersHaveAnExplicitPlaceholder() {
        for (String number : new String[]{null, "", "  "}) {
            assertEquals("登録なし", AssetDetailBinder.value(number, "登録なし"));
        }
    }

    @Test
    public void locationPrefersCurrentThenDefault() {
        AssetResponse present = gson.fromJson(
                "{\"location\":\"使用中の場所\",\"default_location\":\"棚A\"}", AssetResponse.class);
        AssetResponse empty = gson.fromJson(
                "{\"location\":\"  \",\"default_location\":\"棚A\"}", AssetResponse.class);
        assertEquals("使用中の場所", AssetDetailBinder.location(present));
        assertEquals("棚A", AssetDetailBinder.location(empty));
        assertEquals("-", AssetDetailBinder.location(new AssetResponse()));
    }

    @Test
    public void statusColorsMatchSearchDetailsForAllStatuses() {
        assertEquals(R.color.asset_status_normal, AssetDetailBinder.statusColor(1));
        for (int id : new int[]{2, 3, 6}) {
            assertEquals(R.color.asset_status_unavailable, AssetDetailBinder.statusColor(id));
        }
        assertEquals(R.color.asset_status_lent, AssetDetailBinder.statusColor(4));
        assertEquals(R.color.asset_status_disposed, AssetDetailBinder.statusColor(5));
        assertEquals(R.color.white, AssetDetailBinder.statusColor(999));
    }
}
