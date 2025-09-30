import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class TripPoint {

	private double lat; // latitude
	private double lon; // longitude
	private int time; // time in minutes

	private static ArrayList<TripPoint> trip = new ArrayList<>();
	private static ArrayList<TripPoint> movingTrip = new ArrayList<>();

	// default constructor
	public TripPoint() {
		time = 0;
		lat = 0.0;
		lon = 0.0;
	}

	// constructor given time, latitude, and longitude
	public TripPoint(int time, double lat, double lon) {
		this.time = time;
		this.lat = lat;
		this.lon = lon;
	}

	// returns time
	public int getTime() {
		return time;
	}

	// returns latitude
	public double getLat() {
		return lat;
	}

	// returns longitude
	public double getLon() {
		return lon;
	}

	// returns a copy of trip ArrayList
	public static ArrayList<TripPoint> getTrip() {
		return new ArrayList<>(trip);
	}

	// uses the haversine formula for great sphere distance between two points
	public static double haversineDistance(TripPoint first, TripPoint second) {
		// distance between latitudes and longitudes
		double lat1 = first.getLat();
		double lat2 = second.getLat();
		double lon1 = first.getLon();
		double lon2 = second.getLon();

		double dLat = Math.toRadians(lat2 - lat1);
		double dLon = Math.toRadians(lon2 - lon1);

		// convert to radians
		lat1 = Math.toRadians(lat1);
		lat2 = Math.toRadians(lat2);

		// apply formulae
		double a = Math.pow(Math.sin(dLat / 2), 2) +
				Math.pow(Math.sin(dLon / 2), 2) *
						Math.cos(lat1) *
						Math.cos(lat2);
		double rad = 6371;
		double c = 2 * Math.asin(Math.sqrt(a));
		return rad * c;
	}

	// finds the average speed between two TripPoints in km/hr
	public static double avgSpeed(TripPoint a, TripPoint b) {

		int timeInMin = Math.abs(a.getTime() - b.getTime());

		double dis = haversineDistance(a, b);

		double kmpmin = dis / timeInMin;

		return kmpmin * 60;
	}

	// returns the total time of trip in hours
	public static double totalTime() {
		int minutes = trip.get(trip.size() - 1).getTime();
		double hours = minutes / 60.0;
		return hours;
	}

	// finds the total distance traveled over the trip
	public static double totalDistance() throws FileNotFoundException, IOException {

		double distance = 0.0;

		if (trip.isEmpty()) {
			readFile("triplog.csv");
		}

		for (int i = 1; i < trip.size(); ++i) {
			distance += haversineDistance(trip.get(i - 1), trip.get(i));
		}

		return distance;
	}

	public String toString() {

		return null;
	}

	public static void readFile(String filename) throws FileNotFoundException, IOException {

		// construct a file object for the file with the given name.
		File file = new File(filename);

		// construct a scanner to read the file.
		Scanner fileScanner = new Scanner(file);

		// initiliaze trip
		trip = new ArrayList<TripPoint>();

		// create the Array that will store each lines data so we can grab the time,
		// lat, and lon
		String[] fileData = null;

		// grab the next line
		while (fileScanner.hasNextLine()) {
			String line = fileScanner.nextLine();

			// split each line along the commas
			fileData = line.split(",");

			// only write relevant lines
			if (!line.contains("Time")) {
				// fileData[0] corresponds to time, fileData[1] to lat, fileData[2] to lon
				trip.add(new TripPoint(Integer.parseInt(fileData[0]), Double.parseDouble(fileData[1]),
						Double.parseDouble(fileData[2])));
			}
		}

		// close scanner
		fileScanner.close();
	}

	public static int h1StopDetection() {
		if (trip.isEmpty()) {
			try {
				readFile("triplog.csv");
			} catch (IOException e) {
				System.err.println("Error reading the trip log file: " + e.getMessage());
				return 0;
			}
		}

		int stopCount = 0;
		movingTrip = new ArrayList<>();

		for (int i = 0; i < trip.size() - 1; i++) {
			double distance = haversineDistance(trip.get(i), trip.get(i + 1));
			if (distance < 0.6) {
				stopCount++;
			} else {
				movingTrip.add(trip.get(i));
			}
		}

		// Add the last point to movingTrip if it was not part of a stop
		if (!trip.isEmpty() && haversineDistance(trip.get(trip.size() - 2), trip.get(trip.size() - 1)) >= 0.6) {
			movingTrip.add(trip.get(trip.size() - 1));
		}

		return stopCount;
	}

	public static int h2StopDetection() {
		if (trip.isEmpty()) {
			try {
				readFile("triplog.csv");
			} catch (IOException e) {
				System.err.println("Error reading the trip log file: " + e.getMessage());
				return 0;
			}
		}

		int stopCount = 0;
		movingTrip = new ArrayList<>();
		boolean[] isStopPoint = new boolean[trip.size()]; // Tracks if a point is part of a stop zone
		double stopRadius = 0.5; // Define the stop radius (in kilometers)

		// Iterate through each point in the trip
		for (int i = 0; i < trip.size(); i++) {
			int nearbyPoints = 0;

			// Check if there are at least two other points within the stop radius
			for (int j = 0; j < trip.size(); j++) {
				if (i != j && haversineDistance(trip.get(i), trip.get(j)) <= stopRadius) {
					nearbyPoints++;
				}
			}

			// If there are at least two other points within the stop radius, mark it as a
			// stop point
			if (nearbyPoints >= 2) {
				isStopPoint[i] = true;
			}
		}

		// Count stop zones and add moving points to movingTrip
		boolean inStopZone = false;
		for (int i = 0; i < trip.size(); i++) {
			if (isStopPoint[i]) {
				if (!inStopZone) {
					stopCount++; // Increment stop zone count when entering a new stop zone
					inStopZone = true;
				}
			} else {
				inStopZone = false; // Exit stop zone
				movingTrip.add(trip.get(i)); // Add to moving trip
			}
		}

		return stopCount;
	}

	public static double movingTime() {
		if (trip.isEmpty()) {
			try {
				readFile("triplog.csv");
			} catch (IOException e) {
				System.err.println("Error reading the trip log file: " + e.getMessage());
				return 0;
			}
		}
		if (movingTrip.isEmpty()) {
			h2StopDetection();
		}

		if (movingTrip.isEmpty()) {
			return 0.0; // No moving points found
		}

		int totalMovingMinutes = 0;

		// Sum the time differences between consecutive points in movingTrip
		for (int i = 1; i < movingTrip.size(); i++) {
			totalMovingMinutes += Math.abs(movingTrip.get(i).getTime() - movingTrip.get(i - 1).getTime());
		}

		// Convert minutes to hours
		return totalMovingMinutes / 60.0;
	}

	public static double stoppedTime() {
		if (trip.isEmpty()) {
			try {
				readFile("triplog.csv");
			} catch (IOException e) {
				System.err.println("Error reading the trip log file: " + e.getMessage());
				return 0;
			}
		}
		if (movingTrip.isEmpty()) {
			h2StopDetection();
		}

		if (movingTrip.isEmpty()) {
			return 0.0; // No moving points found
		}

		int hours = 0;

		hours = (int) (totalTime() - movingTime());

		return hours; // Return the total stopped time in hours
	}

	public static double avgMovingSpeed() {
		if (trip.isEmpty()) {
			try {
				readFile("triplog.csv");
			} catch (IOException e) {
				System.err.println("Error reading the trip log file: " + e.getMessage());
				return 0;
			}
		}
		if (movingTrip.isEmpty()) {
			h2StopDetection();
		}

		if (movingTrip.isEmpty()) {
			return 0.0; // No moving points found
		}

		double totalDistance = 0.0;

		for (int i = 1; i < movingTrip.size(); i++) {
			totalDistance += haversineDistance(movingTrip.get(i - 1), movingTrip.get(i));
		}

		return totalDistance / movingTime(); // Return the average moving speed in km/h
	}

	public static ArrayList<TripPoint> getMovingTrip() {
		if (trip.isEmpty()) {
			try {
				readFile("triplog.csv");
			} catch (IOException e) {
				System.err.println("Error reading the trip log file: " + e.getMessage());
				return null;
			}
		}
		if (movingTrip.isEmpty()) {
			h2StopDetection();
		}

		return movingTrip; // Return the moving trip points
	}

	public static void main(String[] args) {
		// test the TripPoint class
		try {
			readFile("triplog.csv");
		} catch (IOException e) {
			System.err.println("Error reading the trip log file: " + e.getMessage());
		}

		System.out.println(h2StopDetection());
	}
}
