package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import static org.junit.Assert.*;

import com.google.gson.Gson;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetSetResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetStatusResponse;

public class InventorySelectionTest {
    private final Gson gson = new Gson();

    private AssetSetResponse row(int id, String number, int category, int count, int status) {
        return gson.fromJson("{\"master\":{\"management_number\":\"" + number
                + "\",\"management_category_id\":" + category
                + "},\"asset\":{\"asset_id\":" + id + ",\"management_number\":\"" + number
                + "\",\"quantity\":" + count + ",\"status_id\":" + status
                + ",\"default_location\":\"棚A\"}}", AssetSetResponse.class);
    }

    @Test
    public void scannerAcceptsSingleNumbersWithEnterAndRejectsMultipleReads() {
        for (String suffix : new String[]{"", "\r", "\n", "\r\n"}) {
            assertEquals("EMB-20260101-00001",
                    InventorySelection.normalize(" EMB-20260101-00001" + suffix));
        }
        assertEquals("", InventorySelection.normalize("\r\n"));
        assertEquals("", InventorySelection.normalize("A-1\r\nA-2"));
        assertEquals("", InventorySelection.normalize(null));
    }

    @Test
    public void matchRequiresEntireNumberAndKeepsAllMatchingAssets() {
        AssetSetResponse one = row(1, "A-1", 1, 1, 1);
        AssetSetResponse two = row(2, "A-1", 1, 1, 4);
        List<AssetSetResponse> results = Arrays.asList(null, one, row(0, "A-1", 1, 1, 1),
                row(3, "A-10", 1, 1, 1), new AssetSetResponse(), two);
        assertEquals(Arrays.asList(one, two), InventorySelection.matches(results, "a-1"));
        assertTrue(InventorySelection.matches(results, "A").isEmpty());
        assertTrue(InventorySelection.matches(null, "A-1").isEmpty());
    }

    @Test
    public void groupNoticeCoversBothManagementCategoryAndQuantity() {
        assertFalse(InventorySelection.grouped(row(1, "A", 1, 1, 1)));
        assertTrue(InventorySelection.grouped(row(1, "A", 2, 1, 1)));
        assertTrue(InventorySelection.grouped(row(1, "A", 1, 2, 1)));
    }

    @Test
    public void onlyEnabledManualStatusesAreOptions() {
        for (int id = 0; id <= 7; id++) {
            boolean manual = id == 1 || id == 2 || id == 3 || id == 6;
            String json = "{\"status_id\":" + id + ",\"status_name\":\"test\",\"is_disabled\":";
            AssetStatusResponse enabled = gson.fromJson(json + "false}", AssetStatusResponse.class);
            AssetStatusResponse disabled = gson.fromJson(json + "true}", AssetStatusResponse.class);
            assertEquals(manual, enabled.isSelectable());
            assertFalse(disabled.isSelectable());
            AssetResponse current = row(1, "A", 1, 1, id).getAsset();
            assertEquals(manual, InventorySelection.editable(current));
            assertFalse(InventorySelection.editable(row(1, "A", 1, 0, id).getAsset()));
        }
    }

    @Test
    public void labelsUseMasterAndDistinguishRepairFromDamageOnOldServers() {
        AssetStatusResponse status = gson.fromJson(
                "{\"status_id\":2,\"status_name\":\"故障中\",\"is_disabled\":true}",
                AssetStatusResponse.class);
        assertEquals("故障中", AssetStatusResponse.label(Arrays.asList(status), 2));
        assertEquals("故障", AssetStatusResponse.label(null, 2));
        assertEquals("修理中", AssetStatusResponse.label(null, 3));
        assertEquals("紛失", AssetStatusResponse.label(null, 6));
    }
}
