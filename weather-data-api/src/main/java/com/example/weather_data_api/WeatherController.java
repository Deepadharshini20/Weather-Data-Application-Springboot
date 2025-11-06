package com.example.weather_data_api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/weather")
public class WeatherController { 
	public final WeatherService service;
	// constructor inject
	public WeatherController(WeatherService service) {
		this.service = service;
	}
	
	@GetMapping
	public WeatherResponseDTO getWeather(@RequestParam String location ) {
		return service.getWeather(location); 
	}

}
