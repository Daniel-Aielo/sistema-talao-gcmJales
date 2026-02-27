package com.demo.MVPGCM.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Proxy para tiles meteorologicos do RainViewer
 * Resolve problemas de CORS/Referrer Policy
 * Inclui cache para evitar rate limiting
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherProxyController {

    private static final String RAINVIEWER_HOST = "https://tilecache.rainviewer.com";
    private static final int TIMEOUT_MS = 10000;

    // Cache simples para tiles (expira apos 5 minutos)
    private static final Map<String, CachedTile> tileCache = new ConcurrentHashMap<>();
    private static final long CACHE_DURATION_MS = 5 * 60 * 1000; // 5 minutos

    private static class CachedTile {
        byte[] data;
        long timestamp;
        int statusCode;

        CachedTile(byte[] data, int statusCode) {
            this.data = data;
            this.statusCode = statusCode;
            this.timestamp = System.currentTimeMillis();
        }

        boolean isValid() {
            return System.currentTimeMillis() - timestamp < CACHE_DURATION_MS;
        }
    }

    /**
     * Proxy para tiles de radar do RainViewer
     * URL: /api/weather/radar/{timestamp}/{size}/{z}/{x}/{y}/{colorScheme}/{options}.png
     */
    @GetMapping("/radar/{timestamp}/{size}/{z}/{x}/{y}/{colorScheme}/{options}.png")
    public ResponseEntity<byte[]> getRadarTile(
            @PathVariable String timestamp,
            @PathVariable String size,
            @PathVariable String z,
            @PathVariable String x,
            @PathVariable String y,
            @PathVariable String colorScheme,
            @PathVariable String options) {

        String path = String.format("/v2/radar/%s/%s/%s/%s/%s/%s/%s.png",
                timestamp, size, z, x, y, colorScheme, options);

        return fetchTile(path);
    }

    /**
     * Proxy para tiles de satelite do RainViewer
     */
    @GetMapping("/satellite/{timestamp}/{size}/{z}/{x}/{y}/{colorScheme}/{options}.png")
    public ResponseEntity<byte[]> getSatelliteTile(
            @PathVariable String timestamp,
            @PathVariable String size,
            @PathVariable String z,
            @PathVariable String x,
            @PathVariable String y,
            @PathVariable String colorScheme,
            @PathVariable String options) {

        String path = String.format("/v2/satellite/%s/%s/%s/%s/%s/%s/%s.png",
                timestamp, size, z, x, y, colorScheme, options);

        return fetchTile(path);
    }

    /**
     * Proxy generico para qualquer path do RainViewer
     */
    @GetMapping("/tile/**")
    public ResponseEntity<byte[]> getTile(jakarta.servlet.http.HttpServletRequest request) {
        String path = request.getRequestURI().replace("/api/weather/tile", "");
        System.out.println("[WeatherProxy] Requisicao: " + path);
        return fetchTile(path);
    }

    /**
     * Endpoint de teste para verificar se o proxy funciona
     */
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Weather proxy is working!");
    }

    private ResponseEntity<byte[]> fetchTile(String path) {
        // Verificar cache primeiro
        CachedTile cached = tileCache.get(path);
        if (cached != null && cached.isValid()) {
            if (cached.statusCode == 200 && cached.data != null) {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.IMAGE_PNG);
                headers.setCacheControl("public, max-age=300");
                return new ResponseEntity<>(cached.data, headers, HttpStatus.OK);
            } else if (cached.statusCode == 404) {
                return ResponseEntity.notFound().build();
            }
        }

        String fullUrl = RAINVIEWER_HOST + path;
        try {
            URL url = new URL(fullUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
            connection.setRequestProperty("Accept", "image/png,image/*,*/*;q=0.8");
            connection.setRequestProperty("Accept-Language", "en-US,en;q=0.9");

            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                try (InputStream inputStream = connection.getInputStream()) {
                    byte[] imageData = inputStream.readAllBytes();

                    // Cachear o tile
                    tileCache.put(path, new CachedTile(imageData, 200));

                    // Limpar cache antigo periodicamente
                    if (tileCache.size() > 500) {
                        cleanOldCache();
                    }

                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.IMAGE_PNG);
                    headers.setCacheControl("public, max-age=300");

                    return new ResponseEntity<>(imageData, headers, HttpStatus.OK);
                }
            } else if (responseCode == HttpURLConnection.HTTP_NOT_FOUND) {
                tileCache.put(path, new CachedTile(null, 404));
                return ResponseEntity.notFound().build();
            } else if (responseCode == HttpURLConnection.HTTP_FORBIDDEN) {
                // Rate limited - retornar tile transparente em vez de erro
                System.err.println("[WeatherProxy] Rate limited (403), retornando vazio: " + path);
                return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(new byte[0]);
            } else {
                System.err.println("[WeatherProxy] Erro " + responseCode + ": " + fullUrl);
                return ResponseEntity.status(responseCode).build();
            }
        } catch (IOException e) {
            String msg = e.getMessage();
            if (msg != null && !msg.contains("aborted") && !msg.contains("reset") && !msg.contains("Broken pipe")) {
                System.err.println("[WeatherProxy] IOException: " + msg + " - URL: " + fullUrl);
            }
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }

    private void cleanOldCache() {
        tileCache.entrySet().removeIf(entry -> !entry.getValue().isValid());
    }
}
