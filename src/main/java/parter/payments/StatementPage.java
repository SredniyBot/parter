package parter.payments;

import java.util.List;

/** Страница выписки банка. */
public record StatementPage(List<BankOperation> items, int page, int pages) {
}
