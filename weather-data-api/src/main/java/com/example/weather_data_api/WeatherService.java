package com.example.weather_data_api;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class WeatherService {
	
	public final WebClient weatherWebClient;
	
	public final WebClient geoWebClient;
	
	
	public WeatherService(WebClient weatherWebClient, WebClient geoWebClient) {
		
		this.weatherWebClient = weatherWebClient;
		this.geoWebClient = geoWebClient;
	}


	
	// step -1 get weather data using location
	
	public GeoCodingResponseDTO.Location getCorrdinates(String location){
		GeoCodingResponseDTO response = geoWebClient.get().
				uri(UriBuilder -> UriBuilder.path("/v1/search").
				queryParam("name", location).queryParam("count", 1).queryParam("language", "en").build()).
				retrieve().
				bodyToMono(GeoCodingResponseDTO.class).block();
		
		return (response != null && !response.getResults().isEmpty()) ? response.getResults().get(0) : null;
	}
	
	// step -2 get weather data using lat and long
	
		// https://api.open-meteo.com/v1/forecast?latitude=52.52&longitude=13.41&current_weather=true 
		public WeatherResponseDTO getWeather(String location) {
			
			GeoCodingResponseDTO.Location coordinates = getCorrdinates(location);
			
			if(coordinates == null) {
				return null;
			}
			WeatherApiResponseDTO response = weatherWebClient.get()
					.uri(uriBuilder -> uriBuilder.path("/v1/forecast").
							queryParam("latitude", coordinates.getLatitude())
							.queryParam("longitude", coordinates.getLongtude()).
							queryParam("current_weather", "true").build())
					.retrieve().bodyToMono(WeatherApiResponseDTO.class).block();
			
			WeatherResponseDTO weatherResponseDTO = response.getCurrentWeather();
			// add weather desc and icon
			
			weatherResponseDTO.setWeatherDesc(getWeatherDescription(weatherResponseDTO.getWeatherCode()));
			weatherResponseDTO.setWeatherIcon(getWeatherIcon(weatherResponseDTO.getWeatherCode()));
			
			return weatherResponseDTO;
		}
		
		public String getWeatherDescription(int code) {
			Map<Integer, String> weatherDescriptions = Map.ofEntries(
					Map.entry(0, "Clear sky"),
					Map.entry(1, "Mainly clear"),
					Map.entry (2, "Partly cloudy"),
					Map.entry(3, "Overcast"),
					Map.entry (45, "Fog"),
					Map.entry (48, "Depositing rime fog"),
					Map.entry (51, "Light drizzle"),
					Map.entry (53, "Moderate drizzle"),
					Map.entry (55, "Heavy drizzle"),
					Map.entry (56, "Freezing drizzle"),
					Map.entry (57, "Heavy freezing drizzle"),
					Map.entry(61, "Light rain"),
					Map.entry (63, "Moderate rain"),
					Map.entry (65, "Heavy rain"),
					Map.entry (80, "Rain showers"),
					Map.entry(81, "Heavy rain showers"),
					Map.entry (82, "Violent rain showers"),
					Map.entry (95, "Thunderstorm"),
					Map.entry(96, "Thunderstorm with hail"),
					Map.entry (99, "Severe thunderstorm with hail")
					);
			return weatherDescriptions.getOrDefault(code, "Unknown Weather");
		}
		
		public String getWeatherIcon(int code) {
			Map<Integer, String> weatherIcons = Map.ofEntries(
			Map.entry(0, "☀️"),  // Clear sky
	        Map.entry(1, "🌤️"),  // Mainly clear
	        Map.entry(2, "⛅"),   // Partly cloudy
	        Map.entry(3, "☁️"),  // Overcast
	        Map.entry(45, "🌫️"), // Fog
	        Map.entry(48, "🌁"),  // Depositing rime fog
	        Map.entry(51, "🌦️"), // Light drizzle
	        Map.entry(53, "🌧️"), // Moderate drizzle
	        Map.entry(55, "🌧️"), // Heavy drizzle
	        Map.entry(56, "🌨️"), // Freezing drizzle
	        Map.entry(57, "❄️"),  // Heavy freezing drizzle
	        Map.entry(61, "🌧️"), // Light rain
	        Map.entry(63, "🌧️"), // Moderate rain
	        Map.entry(65, "🌧️"), // Heavy rain
	        Map.entry(80, "🌦️"), // Rain showers
	        Map.entry(81, "🌧️"), // Heavy rain showers
	        Map.entry(82, "⛈️"), // Violent rain showers
	        Map.entry(95, "🌩️"), // Thunderstorm
	        Map.entry(96, "⛈️"), // Thunderstorm with hail
	        Map.entry(99, "⛈️")  // Severe thunderstorm with hail
			);
			return weatherIcons.getOrDefault(code, "❓"); // Default icon if code not found
		}
		
}
