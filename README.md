# GPS Trip Stop Detection

## Project Overview

This project processes a GPS dataset from a multi-day trip log (`triplog.csv`). The core functionality is to analyze the latitude and longitude data to identify "stops"—clusters of data points where the vehicle was stationary. By filtering out these stops, we can calculate more accurate trip statistics, such as total moving time and average moving speed.

The implementation is done in Java and centers around the `TripPoint` class, which encapsulates the logic for data parsing, distance calculation, and stop detection using two distinct heuristics.

## Stop Detection Heuristics

Two heuristics are implemented to determine when a stop occurs:

1)  **Displacement Threshold:** A point is considered part of a stop if its distance from the immediately preceding point is less than or equal to a "displacement threshold" (0.6 km).

2)  **Stop Radius Clustering:** A point is considered part of a stop if it belongs to a group of three or more points that are all within a "stop radius" (0.5 km) of each other. This method identifies stop zones by clustering points that are close to each other, even if they are not consecutive in the log.

## TripPoint Class UML

The `TripPoint` class is the central component of this project. Its structure is outlined below:

<img src=./resources/UML2.PNG width=50% height=50%>

## Key Methods in `TripPoint.java`

### Data Handling and Basic Calculations
*   `TripPoint(int time, double lat, double lon)`: Constructor to initialize a `TripPoint` object.
*   `readFile(String filename)`: Reads and parses the `triplog.csv` file, creating a list of `TripPoint` objects.
*   `getters (getTime, getLat, getLon, getTrip, getMovingTrip)`: Standard getters for class fields and data lists.
*   `haversineDistance(TripPoint a, TripPoint b)`: Calculates the Haversine distance (in km) between two GPS coordinates.
*   `totalTime()`: Returns the total duration of the trip in hours.
*   `totalDistance()`: Returns the total distance of the trip in kilometers.
*   `avgSpeed(TripPoint a, TripPoint b)`: Calculates the average speed (in km/h) between two `TripPoint`s.

### Stop Detection and Analysis
*   `h1StopDetection()`: Implements the first stop-detection heuristic (displacement threshold). It returns the number of stops and populates a `movingTrip` list containing only the points where the vehicle was in motion.
*   `h2StopDetection()`: Implements the second stop-detection heuristic (stop radius clustering). It also returns the number of stops and populates the `movingTrip` list.
*   `movingTime()`: Calculates the total time spent moving, in hours, based on the `movingTrip` list.
*   `stoppedTime()`: Calculates the total time spent stopped, in hours.
*   `avgMovingSpeed()`: Calculates the average speed (in km/h) considering only the moving portions of the trip.

## How to Run

The `Driver.java` class serves as the entry point for the application. It performs the following steps:
1.  Reads the data from `triplog.csv`.
2.  Runs stop detection using both heuristics.
3.  Prints a summary of the trip statistics for each heuristic, including the number of stops, moving time, stopped time, and average moving speed.

To run the project, compile and execute the `Driver` class.
`avgSpeed(TripPoint a, TripPoint b)`: Should return the average speed between two points in kilometers per hour. This method should work no matter which order the points are given in. 

## New Methods (You should implement these for project 3)

`h1StopDetection()`: Should find and return the number of stops in the `trip` ArrayList. Use the first heuristic with a displacement threshold of 0.6 km. The method should also initialize and fill the `movingTrip` ArrayList with only the points that are moving (all the TripPoints minus the stops). Don't actually remove directly from `trip`, only `movingTrip`. This way we keep both the full trip and the moving trip.

`h2StopDetection()`: Should find and return the number of stops in the `trip` ArrayList. Use the second heuristic with a stop radius of 0.5 km. The method should also initialize and fill the `movingTrip` ArrayList with only the points that are moving (all the TripPoints minus the stops). Don't actually remove directly from `trip`, only `movingTrip`. This way we keep both the full trip and the moving trip.

`movingTime()`: Should find and return the amount of time spent moving in hours. 

`stoppedTime()`: Should find and return the amount of time spent stopped in hours. 

`avgMovingSpeed()`: Should find and return the average speed over the course of the trip only considering the moving points. Units should be km/hour. 

`getMovingTrip()`: Should return a copy of the `movingTrip` ArrayList.

## Grading

Plagiarism will not be tolerated under any circumstances. Participating students will be penalized depending on the degree of plagiarism. It includes "No-code" sharing among the students. It can lead to academic misconduct reporting to the authority if identical code is found among students. 

You will be graded on: 
* Zybooks submission: 80 points
* Github commits (10 commits): 10 points
* Javadocs: 10 points

Note that the data file used in Zybooks is different from the one in GitHub so your solution should be a general solution.

Submit your project before the due date/time. **No late submissions allowed.**
