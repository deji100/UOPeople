package com.example.weather;

import com.google.gson.Gson;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Weather Information App (JavaFX)
 * Covers: API integration, GUI, validation, icons, forecast, unit conversion,
 * error handling, search history with timestamps, and dynamic backgrounds.
 */
public class WeatherApp extends Application {

    // ====== CONFIG ======
    private static final String API_KEY = "1e80a649bf884650818ac0e298e81353";
    private static final String CURRENT_URL =
            "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=%s";
    private static final String FORECAST_URL =
            "https://api.openweathermap.org/data/2.5/forecast?q=%s&appid=%s&units=%s";

    // ====== STATE ======
    private final HttpClient http = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    private boolean useCelsius = true; // toggle °C/°F
    private boolean useMetricWind = true; // m/s vs mph

    // ====== UI CONTROLS ======
    private TextField cityField;
    private Button searchBtn;
    private Button unitBtn;

    private Label locationLabel;
    private Label tempLabel;
    private Label humidityLabel;
    private Label windLabel;
    private Label conditionLabel;

    private ImageView iconView;

    private ListView<String> forecastList;
    private ListView<String> historyList;
    private ObservableList<String> historyItems = FXCollections.observableArrayList();

    private BorderPane root;

    @Override
    public void start(Stage stage) {
        root = new BorderPane();
        root.setPadding(new Insets(14));

        // Top: Search Bar + Unit Toggle
        HBox topBar = buildTopBar();
        root.setTop(topBar);

        // Center: Current Weather + Forecast
        HBox center = buildCenterPanel();
        root.setCenter(center);

        // Right: History
        VBox right = buildHistoryPanel();
        root.setRight(right);

        applyDynamicBackground();

        Scene scene = new Scene(root, 980, 520);
        stage.setTitle("Weather Information App (JavaFX)");
        stage.setScene(scene);
        stage.show();
    }

    private HBox buildTopBar() {
        cityField = new TextField();
        cityField.setPromptText("Enter city (e.g., Lagos, Abuja, London)");
        cityField.setPrefWidth(320);

        searchBtn = new Button("Search");
        searchBtn.setOnAction(e -> fetchWeather());

        unitBtn = new Button("Units: °C / m/s");
        unitBtn.setOnAction(e -> {
            useCelsius = !useCelsius;
            useMetricWind = !useMetricWind;
            unitBtn.setText(useCelsius ? "Units: °C / m/s" : "Units: °F / mph");
            // Re-fetch current city to reflect units
            if (!cityField.getText().trim().isEmpty()) fetchWeather();
        });

        Label tip = new Label("Tip: Use full city name for accuracy.");

        HBox top = new HBox(10, cityField, searchBtn, unitBtn, tip);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(8));
        return top;
    }

    private HBox buildCenterPanel() {
        // Current weather card
        VBox currentCard = new VBox(10);
        currentCard.setPadding(new Insets(16));
        currentCard.setPrefWidth(430);
        currentCard.setStyle(cardStyle());

        locationLabel = new Label("Location: —");
        locationLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        iconView = new ImageView();
        iconView.setFitWidth(70);
        iconView.setFitHeight(70);
        iconView.setPreserveRatio(true);

        tempLabel = new Label("Temperature: —");
        humidityLabel = new Label("Humidity: —");
        windLabel = new Label("Wind: —");
        conditionLabel = new Label("Condition: —");

        currentCard.getChildren().addAll(
                locationLabel,
                new HBox(12, iconView, new VBox(8, tempLabel, conditionLabel)),
                humidityLabel,
                windLabel
        );

        // Forecast card
        VBox forecastCard = new VBox(10);
        forecastCard.setPadding(new Insets(16));
        forecastCard.setStyle(cardStyle());
        forecastCard.setPrefWidth(420);

        Label forecastTitle = new Label("Short-Term Forecast");
        forecastTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        forecastList = new ListView<>();
        forecastList.setPrefHeight(320);

        forecastCard.getChildren().addAll(forecastTitle, forecastList);

        HBox center = new HBox(12, currentCard, forecastCard);
        center.setPadding(new Insets(10));
        return center;
    }

    private VBox buildHistoryPanel() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setPrefWidth(260);

        Label title = new Label("Recent Searches");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        historyList = new ListView<>(historyItems);
        historyList.setPrefHeight(420);

        Button clear = new Button("Clear History");
        clear.setOnAction(e -> historyItems.clear());

        box.getChildren().addAll(title, historyList, clear);
        return box;
    }

    /**
     * Fetch current + forecast weather from OpenWeatherMap.
     * Validates input and handles API failures cleanly.
     */
    private void fetchWeather() {
        String city = cityField.getText().trim();

        if (city.isEmpty()) {
            showError("Validation Error", "Please enter a city name.");
            return;
        }

        if (API_KEY == null || API_KEY.isBlank() || API_KEY.contains("PUT_YOUR")) {
            showError("Missing API Key",
                    "Please set your OpenWeatherMap API key in WeatherApp.java (API_KEY).");
            return;
        }

        String units = useCelsius ? "metric" : "imperial"; // OpenWeather units
        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);

        // Build requests
        String currentUrl = String.format(CURRENT_URL, encodedCity, API_KEY, units);
        String forecastUrl = String.format(FORECAST_URL, encodedCity, API_KEY, units);

        searchBtn.setDisable(true);

        // Fetch current weather async
        HttpRequest currentReq = HttpRequest.newBuilder(URI.create(currentUrl)).GET().build();
        HttpRequest forecastReq = HttpRequest.newBuilder(URI.create(forecastUrl)).GET().build();

        http.sendAsync(currentReq, HttpResponse.BodyHandlers.ofString())
                .thenCombine(http.sendAsync(forecastReq, HttpResponse.BodyHandlers.ofString()),
                        (currentRes, forecastRes) -> new ApiResponses(currentRes, forecastRes))
                .thenAccept(responses -> Platform.runLater(() -> {
                    searchBtn.setDisable(false);

                    try {
                        if (responses.current.statusCode() != 200) {
                            showError("API Error",
                                    "Could not fetch weather. Check city name or API key.\nHTTP: " + responses.current.statusCode());
                            return;
                        }

                        if (responses.forecast.statusCode() != 200) {
                            showError("API Error",
                                    "Could not fetch forecast.\nHTTP: " + responses.forecast.statusCode());
                            return;
                        }

                        CurrentWeather cw = gson.fromJson(responses.current.body(), CurrentWeather.class);
                        Forecast fw = gson.fromJson(responses.forecast.body(), Forecast.class);

                        updateCurrentWeatherUI(cw);
                        updateForecastUI(fw);
                        addToHistory(city);

                        applyDynamicBackground();

                    } catch (Exception ex) {
                        showError("Parsing Error",
                                "Weather data received but could not be parsed.\n" + ex.getMessage());
                    }
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        searchBtn.setDisable(false);
                        showError("Request Failed",
                                "Network/API request failed.\n" + ex.getMessage());
                    });
                    return null;
                });
    }

    private void updateCurrentWeatherUI(CurrentWeather cw) {
        String country = (cw.sys != null && cw.sys.country != null) ? cw.sys.country : "";
        locationLabel.setText("Location: " + cw.name + (country.isBlank() ? "" : ", " + country));

        // Temperature
        String tempUnit = useCelsius ? "°C" : "°F";
        tempLabel.setText(String.format("Temperature: %.1f %s", cw.main.temp, tempUnit));

        // Humidity
        humidityLabel.setText("Humidity: " + cw.main.humidity + "%");

        // Wind speed
        double windSpeed = cw.wind.speed; // metric => m/s, imperial => mph (from OpenWeather)
        String windUnit = useMetricWind ? "m/s" : "mph";

        // We toggle both units together. But OpenWeather already returns wind in correct unit
        // for the chosen "units" param. So just display based on toggle label.
        windLabel.setText(String.format("Wind: %.1f %s", windSpeed, windUnit));

        // Condition + icon
        if (cw.weather != null && cw.weather.length > 0) {
            String description = cw.weather[0].description;
            String main = cw.weather[0].main;
            conditionLabel.setText("Condition: " + capitalize(description) + " (" + main + ")");

            // OpenWeather icon URL
            String iconCode = cw.weather[0].icon;
            String iconUrl = "https://openweathermap.org/img/wn/" + iconCode + "@2x.png";
            iconView.setImage(new Image(iconUrl, true));
        } else {
            conditionLabel.setText("Condition: —");
            iconView.setImage(null);
        }
    }

    private void updateForecastUI(Forecast fw) {
        // Show a short list: next 6 entries (~18 hours because forecast is 3-hour steps)
        ObservableList<String> items = FXCollections.observableArrayList();

        if (fw.list == null || fw.list.length == 0) {
            items.add("No forecast available.");
            forecastList.setItems(items);
            return;
        }

        int limit = Math.min(6, fw.list.length);
        String tempUnit = useCelsius ? "°C" : "°F";

        for (int i = 0; i < limit; i++) {
            ForecastItem it = fw.list[i];
            String time = it.dt_txt != null ? it.dt_txt : "—";
            String cond = (it.weather != null && it.weather.length > 0) ? it.weather[0].main : "—";
            items.add(String.format("%s | %.1f %s | %s", time, it.main.temp, tempUnit, cond));
        }

        forecastList.setItems(items);
    }

    private void addToHistory(String city) {
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        historyItems.add(0, stamp + " — " + city);
        // keep last 10
        if (historyItems.size() > 10) {
            historyItems.remove(historyItems.size() - 1);
        }
    }

    /**
     * Dynamic background changes based on time of day:
     * morning/day/evening/night -> different gradients.
     */
    private void applyDynamicBackground() {
        int hour = LocalDateTime.now().getHour();

        // Define simple gradients (no external images needed)
        Stop[] stops;
        if (hour >= 6 && hour < 12) { // morning
            stops = new Stop[]{ new Stop(0, Color.web("#FFFAE3")), new Stop(1, Color.web("#BEE3FF")) };
        } else if (hour >= 12 && hour < 17) { // day
            stops = new Stop[]{ new Stop(0, Color.web("#DFF3FF")), new Stop(1, Color.web("#7CCBFF")) };
        } else if (hour >= 17 && hour < 20) { // evening
            stops = new Stop[]{ new Stop(0, Color.web("#FFD1A6")), new Stop(1, Color.web("#8D78FF")) };
        } else { // night
            stops = new Stop[]{ new Stop(0, Color.web("#0F172A")), new Stop(1, Color.web("#1E3A8A")) };
        }

        LinearGradient gradient = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE, stops
        );

        root.setBackground(new Background(new BackgroundFill(gradient, CornerRadii.EMPTY, Insets.EMPTY)));
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String cardStyle() {
        return "-fx-background-color: rgba(255,255,255,0.85);" +
               "-fx-background-radius: 14;" +
               "-fx-border-radius: 14;" +
               "-fx-border-color: rgba(0,0,0,0.08);" +
               "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 18, 0, 0, 6);";
    }

    private String capitalize(String s) {
        if (s == null || s.isBlank()) return "—";
        return s.substring(0,1).toUpperCase() + s.substring(1);
    }

    public static void main(String[] args) {
        launch(args);
    }

    // ====== Helper container for combining async responses ======
    private record ApiResponses(HttpResponse<String> current, HttpResponse<String> forecast) {}

    // ====== Minimal JSON models (Gson maps fields by name) ======
    private static class CurrentWeather {
        String name;
        Sys sys;
        Main main;
        Wind wind;
        Weather[] weather;
    }
    private static class Sys { String country; }
    private static class Main { double temp; int humidity; }
    private static class Wind { double speed; }
    private static class Weather { String main; String description; String icon; }

    private static class Forecast {
        ForecastItem[] list;
    }
    private static class ForecastItem {
        ForecastMain main;
        Weather[] weather;
        String dt_txt;
    }
    private static class ForecastMain { double temp; }
}
