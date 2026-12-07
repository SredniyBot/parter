package parter;

import java.nio.file.Path;

import parter.config.Settings;
import parter.web.HttpAdapter;

/** Запуск сервиса: java parter.Main config/prod.properties */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        Path settingsFile = Path.of(args.length > 0 ? args[0] : "config/prod.properties");
        App app = App.fromSettings(settingsFile);
        app.start();
        int port = Settings.load(settingsFile).getInt("http.port", 8080);
        new HttpAdapter(app.dispatcher(), port).start();
        System.out.println("Партер слушает порт " + port);
    }
}
