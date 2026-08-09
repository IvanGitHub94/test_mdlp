package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyStore;
import java.security.Provider;
import java.security.Security;
import java.security.cert.X509Certificate;
import java.time.Clock;

@SpringBootApplication
@ConfigurationPropertiesScan
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public RestTemplate restTemplate() {
        configureSslProviderIfRequested();
        return new RestTemplate(new SimpleClientHttpRequestFactory());
    }

    private void configureSslProviderIfRequested() {
        String provider = System.getProperty("mdlp.ssl.provider");
        if (provider == null || provider.trim().isEmpty()) {
            return;
        }

        String protocol = System.getProperty("mdlp.ssl.protocol", "TLS");
        try {
            registerCryptoProProviders();
            SSLContext sslContext = SSLContext.getInstance(protocol, provider);
            sslContext.init(null, trustManagersIfRequested(), null);
            HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
            if (Boolean.getBoolean("mdlp.ssl.trust-all")) {
                HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
            }
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to initialize SSLContext " + protocol + " with provider " + provider,
                    exception
            );
        }
    }

    private void registerCryptoProProviders() throws Exception {
        registerProvider("ru.CryptoPro.JCP.JCP");
        registerProvider("ru.CryptoPro.Crypto.CryptoProvider");
        registerProvider("ru.CryptoPro.reprov.RevCheck");
        registerProvider("ru.CryptoPro.ssl.Provider");
    }

    private void registerProvider(String providerClassName) throws Exception {
        Class<?> providerClass = Class.forName(providerClassName);
        Provider provider = (Provider) providerClass.getDeclaredConstructor().newInstance();
        if (Security.getProvider(provider.getName()) == null) {
            Security.addProvider(provider);
        }
    }

    private TrustManager[] trustManagersIfRequested() {
        if (!Boolean.getBoolean("mdlp.ssl.trust-all")) {
            return gostTrustManagersIfRequested();
        }

        // Diagnostic-only mode for sandbox connectivity checks with GOST TLS.
        return new TrustManager[]{
                new X509TrustManager() {
                    @Override
                    public void checkClientTrusted(X509Certificate[] chain, String authType) {
                    }

                    @Override
                    public void checkServerTrusted(X509Certificate[] chain, String authType) {
                    }

                    @Override
                    public X509Certificate[] getAcceptedIssuers() {
                        return new X509Certificate[0];
                    }
                }
        };
    }

    private TrustManager[] gostTrustManagersIfRequested() {
        String algorithm = System.getProperty("mdlp.ssl.trust-manager-algorithm");
        if (algorithm == null || algorithm.trim().isEmpty()) {
            return null;
        }

        String trustStorePath = System.getProperty("javax.net.ssl.trustStore");
        if (trustStorePath == null || trustStorePath.trim().isEmpty()) {
            throw new IllegalStateException("javax.net.ssl.trustStore is required for " + algorithm);
        }

        try {
            String trustStoreType = System.getProperty("javax.net.ssl.trustStoreType", KeyStore.getDefaultType());
            char[] password = System.getProperty("javax.net.ssl.trustStorePassword", "").toCharArray();

            KeyStore trustStore = KeyStore.getInstance(trustStoreType);
            try (InputStream inputStream = Files.newInputStream(Paths.get(trustStorePath))) {
                trustStore.load(inputStream, password);
            }

            String provider = System.getProperty("mdlp.ssl.trust-manager-provider", "JTLS");
            TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(algorithm, provider);
            trustManagerFactory.init(trustStore);
            return trustManagerFactory.getTrustManagers();
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to initialize trust managers for " + algorithm, exception);
        }
    }
}