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

    @GetMapping("/byCity")
    public String getWeatherByCity(@RequestParam String city) {
        RestTemplate restTemplate = new RestTemplate();

        String geoUrl = GEO_API + "?q=" + city + "&limit=1&appid=" + API_KEY;
        String geoResponse = restTemplate.getForObject(geoUrl, String.class);

        if (geoResponse == null || geoResponse.equals("[]")) {
            return "Error: City not found.";
        }

        String lat = geoResponse.split("\"lat\":")[1].split(",")[0];
        String lon = geoResponse.split("\"lon\":")[1].split(",")[0];

        String weatherUrl = WEATHER_API + "?lat=" + lat + "&lon=" + lon
                + "&units=metric&appid=" + API_KEY;

        String weatherResponse = restTemplate.getForObject(weatherUrl, String.class);

        return (weatherResponse != null) ? weatherResponse : "Error: Unable to fetch weather data.";
    }
}
