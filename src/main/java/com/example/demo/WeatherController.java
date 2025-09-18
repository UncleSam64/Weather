package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/weather")
public class WeatherController {

    private final String WEATHER_API = "https://api.openweathermap.org/data/2.5/weather";
    private final String GEO_API     = "http://api.openweathermap.org/geo/1.0/direct";
    private final String API_KEY     = "5a7876a58dcdee34f7cfd242e8126b33";

    // === Endpoint con lat/lon ===
    @GetMapping()
    public String getWeatherByCoordinates(
            @RequestParam String latitude,
            @RequestParam String longitude) {
        RestTemplate restTemplate = new RestTemplate();
        String url = WEATHER_API + "?lat=" + latitude + "&lon=" + longitude
                + "&units=metric&appid=" + API_KEY;

        String result = restTemplate.getForObject(url, String.class);
        return (result != null) ? result : "Error: Unable to fetch weather data.";
    }

    // === Nuevo endpoint con ciudad ===
    @GetMapping("/byCity")
    public String getWeatherByCity(@RequestParam String city) {
        RestTemplate restTemplate = new RestTemplate();

        // 1. Llamar al Geo API para obtener lat/lon de la ciudad
        String geoUrl = GEO_API + "?q=" + city + "&limit=1&appid=" + API_KEY;
        String geoResponse = restTemplate.getForObject(geoUrl, String.class);

        if (geoResponse == null || geoResponse.equals("[]")) {
            return "Error: City not found.";
        }

        // Para mantenerlo simple, aquí no mapeamos a objeto Java, 
        // tomamos lat y lon directamente con un truco básico
        // (en producción conviene usar un DTO).
        String lat = geoResponse.split("\"lat\":")[1].split(",")[0];
        String lon = geoResponse.split("\"lon\":")[1].split(",")[0];

        // 2. Llamar al Weather API con esas coordenadas
        String weatherUrl = WEATHER_API + "?lat=" + lat + "&lon=" + lon
                + "&units=metric&appid=" + API_KEY;

        String weatherResponse = restTemplate.getForObject(weatherUrl, String.class);

        return (weatherResponse != null) ? weatherResponse : "Error: Unable to fetch weather data.";
    }
}
