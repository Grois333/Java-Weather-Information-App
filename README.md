# Weather Information App - README

**Author:** Isaac Groisman  
**Course:** CS 1103-01 - AY2026-T1  
**Assignment:** Programming Assignment Unit 8

## Project Overview

This Weather Information App is a Java Swing-based desktop application that provides real-time weather information using the OpenWeatherMap API. The application features a user-friendly graphical interface with current weather display, 3-day forecasts, search history tracking, and dynamic backgrounds.

## Features Implemented

### ✅ Core Requirements

1. **API Integration**
   - Uses OpenWeatherMap API for real-time weather data
   - Fetches both current weather and forecast information
   - Proper API key management and error handling

2. **GUI Design (Java Swing)**
   - Clean, intuitive interface with multiple panels
   - Input field for city name
   - Clear display of weather information
   - Visual organization using BorderLayout and BoxLayout

3. **Weather Information Display**
   - Temperature (current and feels-like)
   - Humidity percentage
   - Wind speed
   - Weather conditions with descriptions

4. **Icon Representation**
   - Weather-appropriate emoji icons:
     - ☀ for clear sky
     - ☁ for clouds
     - 🌧 for rain
     - ⛈ for thunderstorms
     - ❄ for snow
     - 🌫 for mist/fog

5. **Forecast Display**
   - 3-day weather forecast
   - Displays date/time, temperature, conditions, and humidity
   - Formatted in an easy-to-read table

6. **Unit Conversion**
   - Toggle between Celsius and Fahrenheit
   - Automatic conversion of wind speed (m/s ↔ mph)
   - Updates all displayed values dynamically

7. **Error Handling**
   - Invalid city name validation
   - Network connection error handling
   - API response code checking (404 for city not found)
   - User-friendly error messages via dialog boxes

8. **History Tracking**
   - Stores last 10 weather searches
   - Displays timestamps for each search
   - Double-click to re-search from history
   - Automatic list management

9. **Dynamic Backgrounds**
   - Background changes based on time of day:
     - Morning (6 AM - 12 PM): Light blue
     - Afternoon (12 PM - 6 PM): Sky blue
     - Evening (6 PM - 9 PM): Orange/pink (sunset)
     - Night (9 PM - 6 AM): Dark blue

## Prerequisites

### Required Software
- **Java Development Kit (JDK)** 8 or higher
- **VS Code** with Java Extension Pack (or any Java IDE)
- **Internet connection** for API calls

### Required Library
- **JSON.org library** (org.json)

### Getting the JSON Library

**Option 1: Download JAR file**
1. Download `json-20230227.jar` from: https://mvnrepository.com/artifact/org.json/json
2. Place it in a `lib` folder in your project directory

**Option 2: Using Maven**
Add to pom.xml:
```xml
<dependency>
    <groupId>org.json</groupId>
    <artifactId>json</artifactId>
    <version>20230227</version>
</dependency>
```

## Setup Instructions

### Step 1: Get Your API Key

1. Go to [OpenWeatherMap](https://openweathermap.org/api)
2. Sign up for a free account
3. Navigate to "API Keys" section
4. Copy your API key

### Step 2: Configure the Application

1. Open `WeatherApp.java`
2. Find line 31: `private static final String API_KEY = "YOUR_API_KEY_HERE";`
3. Replace `"YOUR_API_KEY_HERE"` with your actual API key:
   ```java
   private static final String API_KEY = "abc123def456ghi789jkl";
   ```

### Step 3: Compile the Application

**Using VS Code Terminal (Windows 10):**

```bash
# Navigate to your project directory
cd path\to\your\project

# Compile with JSON library
javac -cp ".;lib\json-20230227.jar" WeatherApp.java
```

**Note:** On Windows, use semicolon (;) as classpath separator. On Mac/Linux, use colon (:)

### Step 4: Run the Application

```bash
# Run with JSON library in classpath
java -cp ".;lib\json-20230227.jar" WeatherApp
```

## How to Use the Application

### Basic Usage

1. **Launch the Application**
   - Run the compiled Java file
   - The main window will appear with a dynamic background

2. **Search for Weather**
   - Enter a city name in the text field (e.g., "London", "New York", "Tokyo")
   - Click "Search" button or press Enter
   - Weather information will be displayed

3. **View Weather Information**
   - **Current Temperature**: Large display in center
   - **Weather Icon**: Visual representation of conditions
   - **Condition Description**: Text description below temperature
   - **Humidity**: Percentage with water droplet icon
   - **Wind Speed**: Speed with wind icon

4. **View Forecast**
   - Check the "3-Day Forecast" section at the bottom
   - Shows predictions for the next 3 days
   - Includes date/time, temperature, conditions, and humidity

5. **Change Temperature Units**
   - Use the "Temperature Unit" dropdown at the top
   - Select "Celsius" or "Fahrenheit"
   - All temperatures update automatically

6. **Access Search History**
   - View your recent searches on the right panel
   - Each entry shows city name and timestamp
   - Double-click any entry to search again

### Example Searches for Testing

Try these cities to see different weather conditions:

1. **Sunny Weather**: "Phoenix" or "Dubai"
2. **Rainy Weather**: "Seattle" or "London"
3. **Snowy Weather**: "Reykjavik" (in winter)
4. **Your Location**: "Haifa" or "Tel Aviv"
5. **International Cities**: "Tokyo", "Paris", "Sydney"

## Code Structure

### Main Components

1. **WeatherApp Class (extends JFrame)**
   - Main application class
   - Manages GUI and application state

2. **GUI Panels**
   - `topPanel`: Search bar and unit selector
   - `centerPanel`: Current weather display
   - `bottomPanel`: Forecast area
   - `rightPanel`: Search history

3. **Key Methods**
   - `searchWeather()`: Handles user search requests
   - `fetchWeatherData()`: API call for current weather
   - `fetchForecastData()`: API call for forecast
   - `displayWeatherData()`: Updates GUI with weather info
   - `displayForecast()`: Shows forecast data
   - `convertUnits()`: Handles temperature unit conversion
   - `updateBackground()`: Dynamic background based on time

4. **Inner Class**
   - `WeatherSearch`: Stores search history with timestamps

## Technical Implementation Details

### Design Patterns Used

1. **MVC-like Structure**: Separation of data retrieval, processing, and display
2. **Event-Driven Programming**: ActionListeners for user interactions
3. **Error Handling**: Try-catch blocks for robust operation

### Java Swing Components Used

- `JFrame`: Main application window
- `JPanel`: Container panels with different layouts
- `JTextField`: User input for city name
- `JLabel`: Display weather information
- `JButton`: Search trigger
- `JComboBox`: Unit selection dropdown
- `JTextArea`: Multi-line forecast display
- `JList`: Search history display
- `JScrollPane`: Scrollable areas

### Layouts Used

- `BorderLayout`: Main panel organization
- `FlowLayout`: Top panel arrangement
- `BoxLayout`: Vertical stacking in center panel
- `GridLayout`: Weather details grid

## Troubleshooting

### Common Issues

**Problem**: "City not found" error
- **Solution**: Check spelling, try full city name, ensure internet connection

**Problem**: Compilation error about JSON classes
- **Solution**: Ensure JSON library is in classpath during compilation and execution

**Problem**: API key not working
- **Solution**: 
  - Verify API key is correctly copied
  - Wait 10-15 minutes after creating new API key (activation time)
  - Check OpenWeatherMap account status

**Problem**: Application window doesn't appear
- **Solution**: Check Java version (needs JDK 8+), try running from command line to see error messages

**Problem**: Background doesn't change
- **Solution**: Background changes based on system time - wait for time period change or manually test by changing system time

## API Usage Notes

- **Free Tier Limits**: 1,000 API calls per day
- **Rate Limiting**: 60 calls per minute
- **API Key Activation**: May take 10-15 minutes after registration
- **Data Update Frequency**: Weather data updates every 10 minutes

## Assignment Requirements

- ✅ API Integration with OpenWeatherMap
- ✅ Java Swing GUI implementation
- ✅ User input for city name
- ✅ Display temperature, humidity, wind speed, conditions
- ✅ Weather condition icons
- ✅ 3-day forecast display
- ✅ Unit conversion (Celsius/Fahrenheit)
- ✅ Error handling for invalid input and API failures
- ✅ Search history with timestamps
- ✅ Dynamic backgrounds based on time of day
- ✅ Well-commented code
- ✅ README documentation

## References

This project was developed using concepts from:

1. **Eck, D. J. (2022).** *Introduction to programming using java version 9, JavaFX edition.* Licensed under CC 4.0.  
   https://math.hws.edu/javanotes/  
   - Chapter 6: Introduction to GUI Programming

2. **Morelli, R. & Wade, R.** *Java, Java, Java - Object-Oriented Programming.* LibreTexts Engineering. Licensed under CC 4.0.  
   https://eng.libretexts.org/Bookshelves/Computer_Science/Programming_Languages/Java_Java_Java_-_Object-Oriented_Programming_(Morelli_and_Walde)/13%3A_Graphical_User_Interfaces  
   - Chapter 13: Graphical User Interfaces

3. **OpenWeatherMap API Documentation**  
   https://openweathermap.org/api


---

**License**: Educational use only - CS 1103-01 Assignment  
**Last Updated**: October 2025