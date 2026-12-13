package jp.ac.shibaura_it.dlab.ise.lims_android.util;

import jp.ac.shibaura_it.dlab.ise.lims_android.network.LendResponse;

import java.util.List;

public final class ReturnInputValidator {

    private ReturnInputValidator() {
    }

    public static LendResponse requireSingleOutstandingLend(List<LendResponse> lends) {
        if (lends == null || lends.isEmpty()) {
            throw new IllegalArgumentException("貸出中のデータが見つかりません");
        }
        if (lends.size() > 1) {
            throw new IllegalArgumentException("同じ備品番号の貸出が複数あります。Web版で返却対象を選んでください");
        }

        LendResponse lend = lends.get(0);
        if (lend == null || lend.getLendUlid() == null || lend.getLendUlid().trim().isEmpty()) {
            throw new IllegalArgumentException("返却対象の貸出IDを取得できません");
        }
        if (lend.getReturned() || lend.getRemainingQuantity() <= 0) {
            throw new IllegalArgumentException("返却可能な数量がありません");
        }
        return lend;
    }

    public static int parseReturnQuantity(String quantityText, int maxQuantity) {
        if (maxQuantity <= 0) {
            throw new IllegalArgumentException("返却可能な数量がありません");
        }

        if (quantityText == null || quantityText.trim().isEmpty()) {
            throw new IllegalArgumentException("返却数量を入力してください");
        }

        final int quantity;
        try {
            quantity = Integer.parseInt(quantityText.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("返却数量は整数で入力してください", exception);
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("返却数量は1以上で入力してください");
        }

        if (quantity > maxQuantity) {
            throw new IllegalArgumentException("返却数量が貸出数量を超えています");
        }

        return quantity;
    }
}
