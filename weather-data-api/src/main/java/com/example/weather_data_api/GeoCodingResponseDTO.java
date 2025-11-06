package com.example.weather_data_api;

import java.util.List;

import lombok.Data;

@Data
public class GeoCodingResponseDTO {
	private List<Location> results;
	
	public List<Location> getResults() {
		return results;
	}

	public void setResults(List<Location> results) {
		this.results = results;
	}

	public static class Location{
		private double latitude;
		private double longtude;
		public double getLatitude() {
			return latitude;
		}
		public void setLatitude(double latitude) {
			this.latitude = latitude;
		}
		public double getLongtude() {
			return longtude;
		}
		public void setLongtude(double longtude) {
			this.longtude = longtude;
		}
		
	}
	
	
}
