package parter.web;

import parter.orders.PaymentCallback;

/** Сюда банк присылает уведомление об оплате: POST /bank/notify, параметры order, payment и amount. */
public class BankNotifyHandler implements Handler {

    private final PaymentCallback callback;

    public BankNotifyHandler(PaymentCallback callback) {
        this.callback = callback;
    }

    @Override
    public Response handle(Request request) {
        callback.paid(Long.parseLong(request.param("order")), request.param("payment"),
                Long.parseLong(request.param("amount")));
        return Response.ok("принято");
    }
}
