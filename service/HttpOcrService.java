package service;

import config.EnvLoader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import model.OcrValidationResult;

public class HttpOcrService implements OcrService {

    private static final String DEFAULT_OCR_URL = "https://artisantz-pos.nivor.id/api/ocr/validate";
    private static final long MAX_FILE_BYTES = 5L * 1024 * 1024;

    private final String endpointUrl;
    private final HttpClient httpClient;

    public HttpOcrService() {
        this(resolveUrlFromEnv());
    }

    public HttpOcrService(String endpointUrl) {
        this.endpointUrl = endpointUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    @Override
    public OcrValidationResult validateProof(Path imageFile, long nominal) throws IOException, InterruptedException {
        if (imageFile == null || !Files.isRegularFile(imageFile)) {
            throw new IOException("File bukti transfer tidak ditemukan.");
        }
        if (nominal <= 0) {
            throw new IllegalArgumentException("Nominal harus lebih dari 0.");
        }
        long size = Files.size(imageFile);
        if (size > MAX_FILE_BYTES) {
            throw new IOException("Ukuran file melebihi batas maksimal 5 MB.");
        }

        String contentType = detectContentType(imageFile);
        String boundary = "----ArtisantzOcrBoundary" + UUID.randomUUID().toString().replace("-", "");
        byte[] body = buildMultipartBody(boundary, imageFile, contentType, nominal);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpointUrl))
                .timeout(Duration.ofSeconds(45))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        String json = response.body() == null ? "" : response.body();

        if (response.statusCode() >= 500) {
            throw new IOException("Server OCR error (HTTP " + response.statusCode() + "): " + extractString(json, "message", json));
        }

        return parseResponse(json, response.statusCode());
    }

    private static String resolveUrlFromEnv() {
        try {
            EnvLoader loader = new EnvLoader(Path.of(".env"));
            String url = loader.getOrDefault("OCR_API_URL", DEFAULT_OCR_URL).trim();
            return url.isEmpty() ? DEFAULT_OCR_URL : url;
        } catch (Exception ignored) {
            return DEFAULT_OCR_URL;
        }
    }

    private static String detectContentType(Path file) throws IOException {
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (name.endsWith(".png")) {
            return "image/png";
        }
        if (name.endsWith(".webp")) {
            return "image/webp";
        }
        throw new IOException("Format file harus JPG, PNG, atau WebP.");
    }

    private static byte[] buildMultipartBody(String boundary, Path imageFile, String contentType, long nominal)
            throws IOException {
        String crlf = "\r\n";
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Part 1: nominal
        out.write(("--" + boundary + crlf).getBytes(StandardCharsets.UTF_8));
        out.write(("Content-Disposition: form-data; name=\"nominal\"" + crlf + crlf).getBytes(StandardCharsets.UTF_8));
        out.write((nominal + crlf).getBytes(StandardCharsets.UTF_8));

        // Part 2: bukti (file)
        String fileName = imageFile.getFileName().toString().replace("\"", "");
        out.write(("--" + boundary + crlf).getBytes(StandardCharsets.UTF_8));
        out.write(("Content-Disposition: form-data; name=\"bukti\"; filename=\"" + fileName + "\"" + crlf)
                .getBytes(StandardCharsets.UTF_8));
        out.write(("Content-Type: " + contentType + crlf + crlf).getBytes(StandardCharsets.UTF_8));
        out.write(Files.readAllBytes(imageFile));
        out.write(crlf.getBytes(StandardCharsets.UTF_8));

        // End boundary
        out.write(("--" + boundary + "--" + crlf).getBytes(StandardCharsets.UTF_8));
        return out.toByteArray();
    }

    private static OcrValidationResult parseResponse(String json, int statusCode) {
        boolean valid = statusCode >= 200 && statusCode < 300 && extractBoolean(json, "valid", false);
        boolean unreadable = extractBoolean(json, "ocr_unreadable", false);
        String message = extractString(json, "message",
                valid ? "Bukti transfer valid." : "Validasi OCR gagal (HTTP " + statusCode + ").");

        String checksSection = extractObject(json, "checks");
        boolean recipientOk = extractBoolean(checksSection, "recipient", false);
        boolean dateOk = extractBoolean(checksSection, "date", false);
        boolean amountOk = extractBoolean(checksSection, "amount", false);

        String parsedSection = extractObject(json, "text-parsed");
        String parsedRecipient = extractString(parsedSection, "recipient", null);
        String parsedDate = extractString(parsedSection, "date", null);
        Long parsedAmount = extractLong(parsedSection, "amount");

        return new OcrValidationResult(
                valid,
                unreadable,
                message,
                recipientOk,
                dateOk,
                amountOk,
                parsedRecipient,
                parsedDate,
                parsedAmount);
    }

    private static String extractObject(String json, String key) {
        if (json == null || json.isEmpty()) {
            return "";
        }
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\\{([^}]*)\\}");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : "";
    }

    private static boolean extractBoolean(String json, String key, boolean fallback) {
        if (json == null || json.isEmpty()) {
            return fallback;
        }
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(true|false)");
        Matcher m = p.matcher(json);
        return m.find() ? Boolean.parseBoolean(m.group(1)) : fallback;
    }

    private static String extractString(String json, String key, String fallback) {
        if (json == null || json.isEmpty()) {
            return fallback;
        }
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher m = p.matcher(json);
        if (!m.find()) {
            return fallback;
        }
        return m.group(1)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n");
    }

    private static Long extractLong(String json, String key) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(\\d+)");
        Matcher m = p.matcher(json);
        return m.find() ? Long.parseLong(m.group(1)) : null;
    }
}
