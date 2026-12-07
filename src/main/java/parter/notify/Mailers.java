package parter.notify;

import parter.config.Settings;

/** Выбирает способ отправки писем по настройке mail.mode: gateway — настоящая отправка, log — только журнал. */
public final class Mailers {

    private Mailers() {
    }

    public static Mailer fromSettings(Settings settings) {
        String mode = settings.get("mail.mode", "gateway");
        return switch (mode) {
            case "gateway" -> new GatewayMailer(settings.require("mail.gateway.url"),
                    settings.require("mail.gateway.key"));
            case "log" -> new LogMailer();
            default -> throw new IllegalArgumentException("неизвестный режим почты: " + mode);
        };
    }
}
