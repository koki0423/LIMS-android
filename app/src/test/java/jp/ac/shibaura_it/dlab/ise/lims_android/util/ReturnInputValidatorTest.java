package jp.ac.shibaura_it.dlab.ise.lims_android.util;

import jp.ac.shibaura_it.dlab.ise.lims_android.network.LendResponse;
import com.google.gson.Gson;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class ReturnInputValidatorTest {

    @Test
    public void singlePartialLendReturnsOnlyOutstandingQuantity() {
        LendResponse lend = new Gson().fromJson(
                "{\"lend_ulid\":\"A\",\"quantity\":3,\"returned_quantity\":1,\"returned\":false}", LendResponse.class);
        LendResponse target = ReturnInputValidator.requireSingleOutstandingLend(Collections.singletonList(lend));
        assertEquals("A", target.getLendUlid());
        assertEquals(2, target.getRemainingQuantity());
    }

    @Test
    public void refusesAmbiguousLends() {
        Gson gson = new Gson();
        LendResponse first = gson.fromJson("{\"lend_ulid\":\"A\",\"quantity\":1}", LendResponse.class);
        LendResponse second = gson.fromJson("{\"lend_ulid\":\"B\",\"quantity\":1}", LendResponse.class);
        assertThrows(IllegalArgumentException.class,
                () -> ReturnInputValidator.requireSingleOutstandingLend(Arrays.asList(first, second)));
    }

    @Test
    public void handlesBothEmptyApiResponses() {
        assertThrows(IllegalArgumentException.class,
                () -> ReturnInputValidator.requireSingleOutstandingLend(null));
        assertThrows(IllegalArgumentException.class,
                () -> ReturnInputValidator.requireSingleOutstandingLend(Collections.emptyList()));
    }

    @Test
    public void refusesLendWithNoOutstandingQuantity() {
        LendResponse lend = new Gson().fromJson(
                "{\"lend_ulid\":\"A\",\"quantity\":1,\"returned_quantity\":1}", LendResponse.class);
        assertThrows(IllegalArgumentException.class,
                () -> ReturnInputValidator.requireSingleOutstandingLend(Collections.singletonList(lend)));
    }

    @Test
    public void parseReturnQuantity_acceptsValidQuantity() {
        assertEquals(1, ReturnInputValidator.parseReturnQuantity("1", 3));
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseReturnQuantity_rejectsZero() {
        ReturnInputValidator.parseReturnQuantity("0", 3);
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseReturnQuantity_rejectsQuantityOverLimit() {
        ReturnInputValidator.parseReturnQuantity("4", 3);
    }
}
