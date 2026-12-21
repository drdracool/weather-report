
<img width="3190" height="1998" alt="image" src="https://github.com/user-attachments/assets/16b3c153-07fb-4a16-9504-24edd9bcc030" />


# Daily activity recommendation based on weather


An app that shows daily and hourly weather scores for four different kinds of activities (walking, cycling, motorcycling, picnic) in user-selected locations, helping users decide on the activity of the day.<br>
Inspired by my husband who recently got his first motorcycle.<br>

## Techs
- **Backend**: Spring Boot
- **Server-side rendering**: Thymeleaf
- **Database**: PostgreSQL
- **Communication**: Kafka, Docker
- **Test**: Mockito, Testcontainers, Jacoco
- **Code quality**: Spotless, Spotbugs
- **External API**: [Tomorrow.io](https://docs.tomorrow.io/reference/weather-forecast) (weather data), [Geoapify](https://apidocs.geoapify.com/docs/timezone/) (timezone)
- **UI Design**: Claude

## Architecture

The project contains three Gradle sub-modules, respectively weather-producer, weather-storer, and weather-displayer.<br>
- `weather-producer`: fetch weather data from external apis<br>
- `weather-storer`: store weather data; maintain locations list<br>
- `weather-displayer`: calculate final score based on weather data; render UI<br>

## Feature

### Main Content
Shows an overview of all activity scores for one location, all scores colored based on their value.<br>
User can select one day in the next week and one activity to view the detailed description and hourly breakdown.<br>

<img width="2563" height="1438" alt="image" src="https://github.com/user-attachments/assets/94fd3ffa-29a8-4990-8d88-41d5a1a7b1a7" />

### Calculation breakdown
Explains how the activity score is calculated, providing more insight to the actual weather condition<br>
#### Calculation mechanism:
1. Check if the weather code raises an red flag (raining, snowing etc.). If so, the score would be 0.
2. Perform the actual calculation if there is no red flag based on the criteria in `weather-rating-system.json`: each activity depends on different weather info, which have their own criteria and weight.<br>

<img width="2563" height="1438" alt="image" src="https://github.com/user-attachments/assets/79bf1d43-fa75-47f2-b830-96aef2dd7729" />

### Sidebar
Shows an overview of all activity scores for the selected day and location. <br>
#### User can:
1. Add new location
2. Delete an existing location
3. View the actual weather data of an existing location

#### Add new location
When user inputs a location and clicks on "search", a pop-up with the most likely location and the weather data will be shown.<br>
User can cancel the search or add the location to the list.<br>

<img width="3205" height="2011" alt="image" src="https://github.com/user-attachments/assets/99f8d099-aa07-4e41-bd9a-6db248187868" />

#### Delete an existing location
User can click on "x" to remove an existing location.

#### View weather of an existing location
User can click on the cloud icon to see the actual weather data of a location<br>

<img width="3205" height="2011" alt="image" src="https://github.com/user-attachments/assets/573025aa-8eb6-4437-b190-e73246e21e92" />






