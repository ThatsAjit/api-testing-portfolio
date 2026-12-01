package com.insurance.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Reads config.properties; a system property or an upper-case env var (base.url -> BASE_URL) overrides a key. */
public final class ConfigReader {

    private static final Properties PROPS = load();

    private ConfigReader() {
    }

    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config.properties", e);
        }
        return p;
    }

    public static String get(String key) {
        String sys = System.getProperty(key);
        if (sys != null && !sys.isBlank()) {
            return sys;
        }
        String env = System.getenv(key.toUpperCase().replace('.', '_'));
        if (env != null && !env.isBlank()) {
            return env;
        }
        String value = PROPS.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing config key: " + key);
        }
        return value;
    }

    /** True when the suite should start its own WireMock stub instead of calling a deployed API. */
    public static boolean isEmbedded() {
        return "embedded".equalsIgnoreCase(get("base.url"));
    }

    public static String baseUrl() {
        String url = get("base.url");
        if ("embedded".equalsIgnoreCase(url)) {
            throw new IllegalStateException("The embedded stub has not been started yet (see Hooks)");
        }
        return url.replaceAll("/+$", "");
    }

    public static int timeoutSeconds() {
        return Integer.parseInt(get("timeout.seconds"));
    }

    public static String apiKey() {
        return get("api.key");
    }
}
