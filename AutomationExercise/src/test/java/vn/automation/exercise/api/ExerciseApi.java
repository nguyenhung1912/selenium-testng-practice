package vn.automation.exercise.api;

import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;
import com.google.gson.*;
import vn.automation.exercise.core.Config;
import vn.automation.exercise.model.*;

public final class ExerciseApi {
    private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30))
            .followRedirects(HttpClient.Redirect.NORMAL).build();
    private static List<Product> catalog;
    private ExerciseApi() {}
    private static JsonObject request(String method, String path, Map<String, String> values, int... expected) {
        try {
            HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(Config.baseUrl() + path))
                    .timeout(Duration.ofSeconds(45));
            if (method.equals("GET")) request.GET();
            else {
                String body = values.entrySet().stream().map(e -> encode(e.getKey()) + "=" + encode(e.getValue()))
                        .collect(Collectors.joining("&"));
                request.header("Content-Type", "application/x-www-form-urlencoded")
                        .method(method, HttpRequest.BodyPublishers.ofString(body));
            }
            HttpResponse<String> response = CLIENT.send(request.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) throw new IllegalStateException("HTTP " + response.statusCode() + " at " + path);
            JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
            if (Arrays.stream(expected).noneMatch(code -> code == json.get("responseCode").getAsInt()))
                throw new IllegalStateException(path + " response: " + json);
            return json;
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IllegalStateException(path + " interrupted", e); }
        catch (java.io.IOException e) { throw new IllegalStateException("Cannot reach " + path, e); }
    }
    private static String encode(String value) { return URLEncoder.encode(value, StandardCharsets.UTF_8); }
    public static void create(User user) {
        Map<String, String> fields = new LinkedHashMap<>();
        Map<String, String> mapping = Map.ofEntries(
                Map.entry("name", "name"), Map.entry("email", "email"), Map.entry("password", "password"),
                Map.entry("title", "title"), Map.entry("birth_date", "day"), Map.entry("birth_month", "month"),
                Map.entry("birth_year", "year"), Map.entry("firstname", "firstName"), Map.entry("lastname", "lastName"),
                Map.entry("company", "company"), Map.entry("address1", "address1"), Map.entry("address2", "address2"),
                Map.entry("country", "country"), Map.entry("state", "state"), Map.entry("city", "city"),
                Map.entry("zipcode", "zipcode"), Map.entry("mobile_number", "mobile"));
        mapping.forEach((apiKey, dataKey) -> fields.put(apiKey, user.get(dataKey)));
        request("POST", "/api/createAccount", fields, 201);
    }
    public static void delete(User user) {
        if (!user.email().matches("ae\\.[a-f0-9]{32}@example\\.com"))
            throw new IllegalArgumentException("Refusing to delete an account outside generated test fixtures");
        request("DELETE", "/api/deleteAccount", Map.of("email", user.email(), "password", user.password()), 200, 404);
    }
    public static synchronized List<Product> products() {
        if (catalog == null) {
            List<Product> products = new ArrayList<>();
            for (JsonElement item : request("GET", "/api/productsList", Map.of(), 200).getAsJsonArray("products")) {
                JsonObject p = item.getAsJsonObject();
                JsonObject category = p.getAsJsonObject("category");
                products.add(new Product(p.get("id").getAsInt(), p.get("name").getAsString(),
                        p.get("price").getAsString(), p.get("brand").getAsString(),
                        category.getAsJsonObject("usertype").get("usertype").getAsString() + " > " + category.get("category").getAsString()));
            }
            if (products.isEmpty()) throw new IllegalStateException("API catalog is empty");
            if (products.stream().map(Product::id).distinct().count() != products.size())
                throw new IllegalStateException("API catalog contains duplicate IDs");
            catalog = List.copyOf(products);
        }
        return catalog;
    }
}
