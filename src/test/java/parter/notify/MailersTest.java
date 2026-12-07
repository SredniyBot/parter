package parter.notify;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import org.junit.jupiter.api.Test;

import parter.config.Settings;

class MailersTest {

    @Test
    void logModeKeepsLettersInTheLog() {
        Settings settings = Settings.of(Map.of("mail.mode", "log"));

        assertInstanceOf(LogMailer.class, Mailers.fromSettings(settings));
    }

    @Test
    void gatewayModeSendsThroughTheGateway() {
        Settings settings = Settings.of(Map.of("mail.mode", "gateway",
                "mail.gateway.url", "https://mail.parter.example", "mail.gateway.key", "test-key"));

        assertInstanceOf(GatewayMailer.class, Mailers.fromSettings(settings));
    }

    @Test
    void unknownModeIsRefused() {
        Settings settings = Settings.of(Map.of("mail.mode", "pigeon"));

        assertThrows(IllegalArgumentException.class, () -> Mailers.fromSettings(settings));
    }
}
