package jp.ac.shibaura_it.dlab.ise.lims_android.network;

import com.google.gson.Gson;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ReturnResponseTest {
    private final Gson gson = new Gson();

    @Test
    public void historyResponseIncludesTheReturnedEquipmentAndBorrower() {
        ReturnResponse[] history = gson.fromJson("[{"
                + "\"return_id\":42,\"return_ulid\":\"01JABCDE123456789012345678\","
                + "\"management_number\":\"PC-001\",\"asset_name\":\"ノートPC\","
                + "\"borrower_id\":\"24A1234\",\"lent_at\":\"1970-01-01T00:00:00Z\","
                + "\"returned_at\":\"1970-01-01T01:00:00Z\",\"quantity\":2}]", ReturnResponse[].class);

        ReturnResponse item = history[0];
        assertEquals("01JABCDE123456789012345678", item.getReturnKey());
        assertEquals("PC-001", item.getManagementNumber());
        assertEquals("ノートPC", item.getAssetName());
        assertEquals("24A1234", item.getBorrowerId());
        assertEquals(new Date(0), item.getLentAt());
        assertEquals(new Date(3600000), item.getReturnedAt());
        assertEquals(2, item.getQuantity());
    }

    @Test
    public void detailCanUseNumericIdWhenUlidIsMissing() {
        ReturnResponse item = gson.fromJson("{\"return_id\":42}", ReturnResponse.class);
        ReturnResponse missingId = gson.fromJson("{}", ReturnResponse.class);

        assertEquals("42", item.getReturnKey());
        assertNull(item.getAssetName());
        assertNull(missingId.getReturnKey());
    }
}
