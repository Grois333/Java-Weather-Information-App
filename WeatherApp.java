import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import org.json.JSONObject;
import org.json.JSONArray;

/**
 * Weather Information App - CS 1103-01 Programming Assignment Unit 8
 * Author: Isaac Groisman
 * 
 * This application provides real-time weather information using the OpenWeatherMap API.
 * It features a graphical user interface built with Java Swing, displaying current weather
 * conditions, forecasts, and maintaining a search history.
 * 
 * References:
 * - Eck, D. J. (2022). Introduction to programming using java version 9, JavaFX edition.
 * - Morelli, R. & Wade, R. Java, Java, Java - Object-Oriented Programming. Chapter 13.
 */
public class WeatherApp extends JFrame {
    
    // API Configuration - Replace with your OpenWeatherMap API key
    private static final String API_KEY = "b332d09e3e378ed18e218b176855a743";
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";
    private static final String FORECAST_URL = "https://api.openweathermap.org/data/2.5/forecast";
    
    // GUI Components
    private JTextField cityInputField;
    private JLabel temperatureLabel;
    private JLabel conditionLabel;
    private JLabel humidityLabel;
    private JLabel windSpeedLabel;
    private JLabel weatherIconLabel;
    private JTextArea forecastArea;
    private JComboBox<String> unitSelector;
    private JPanel mainPanel;
    private DefaultListModel<String> historyModel;
    private JList<String> historyList;
    
    // Data storage
    private ArrayList<WeatherSearch> searchHistory;
    private boolean isCelsius = true;
    private double currentTemp = 0;
    private double currentWindSpeed = 0;
    
    /**
     * Inner class to store weather search history with timestamps
     */
    private class WeatherSearch {
        String city;
        String timestamp;
        
        public WeatherSearch(String city) {
            this.city = city;
            this.timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            );
        }
        
        @Override
        public String toString() {
            return city + " - " + timestamp;
        }
    }
    
    /**
     * Constructor - Initializes the Weather App GUI
     */
    public WeatherApp() {
        searchHistory = new ArrayList<>();
        historyModel = new DefaultListModel<>();
        
        setTitle("Weather Information App");
        setSize(800, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initializeComponents();
        updateBackground();
        
        setVisible(true);
    }
    
    /**
     * Initializes all GUI components and layouts
     * Following principles from Eck Chapter 6 and Morelli Chapter 13
     */
    private void initializeComponents() {
        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Top Panel - Search and Unit Conversion
        JPanel topPanel = createTopPanel();
        mainPanel.add(topPanel, BorderLayout.NORTH);
        
        // Center Panel - Weather Display
        JPanel centerPanel = createCenterPanel();
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        // Bottom Panel - Forecast
        JPanel bottomPanel = createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        // Right Panel - History
        JPanel rightPanel = createHistoryPanel();
        mainPanel.add(rightPanel, BorderLayout.EAST);
        
        add(mainPanel);
    }
    
    /**
     * Creates the top panel with search functionality and unit conversion
     */
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setOpaque(false);
        
        JLabel searchLabel = new JLabel("Enter City:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        cityInputField = new JTextField(20);
        cityInputField.setFont(new Font("Arial", Font.PLAIN, 14));
        
        // Add Enter key listener for search
        cityInputField.addActionListener(e -> searchWeather());
        
        JButton searchButton = new JButton("Search");
        searchButton.setFont(new Font("Arial", Font.BOLD, 12));
        searchButton.addActionListener(e -> searchWeather());
        
        // Unit conversion selector
        String[] units = {"Celsius", "Fahrenheit"};
        unitSelector = new JComboBox<>(units);
        unitSelector.addActionListener(e -> convertUnits());
        
        panel.add(searchLabel);
        panel.add(cityInputField);
        panel.add(searchButton);
        panel.add(new JLabel("  Temperature Unit:"));
        panel.add(unitSelector);
        
        return panel;
    }
    
    /**
     * Creates the center panel displaying current weather information
     */
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.DARK_GRAY, 2),
            "Current Weather",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16)
        ));
        
        // Weather icon
        weatherIconLabel = new JLabel("\u2601", SwingConstants.CENTER);
        weatherIconLabel.setFont(new Font("Arial", Font.PLAIN, 80));
        weatherIconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Temperature display
        temperatureLabel = new JLabel("-- °C", SwingConstants.CENTER);
        temperatureLabel.setFont(new Font("Arial", Font.BOLD, 48));
        temperatureLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Condition display
        conditionLabel = new JLabel("Enter a city to see weather", SwingConstants.CENTER);
        conditionLabel.setFont(new Font("Arial", Font.ITALIC, 18));
        conditionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Details panel
        JPanel detailsPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        detailsPanel.setOpaque(false);
        detailsPanel.setBorder(new EmptyBorder(20, 50, 20, 50));
        
        humidityLabel = new JLabel("\uD83D\uDCA7 Humidity: --", SwingConstants.CENTER);
        humidityLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        
        windSpeedLabel = new JLabel("\uD83D\uDCA8 Wind Speed: --", SwingConstants.CENTER);
        windSpeedLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        
        detailsPanel.add(humidityLabel);
        detailsPanel.add(windSpeedLabel);
        
        panel.add(Box.createVerticalStrut(10));
        panel.add(weatherIconLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(temperatureLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(conditionLabel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(detailsPanel);
        
        return panel;
    }
    
    /**
     * Creates the bottom panel for weather forecast display
     */
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.DARK_GRAY, 2),
            "3-Day Forecast",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14)
        ));
        
        forecastArea = new JTextArea(4, 50);
        forecastArea.setEditable(false);
        forecastArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        forecastArea.setText("Search for a city to view the forecast");
        
        JScrollPane scrollPane = new JScrollPane(forecastArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Creates the right panel for search history display
     */
    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.DARK_GRAY, 2),
            "Search History",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12)
        ));
        
        historyList = new JList<>(historyModel);
        historyList.setFont(new Font("Arial", Font.PLAIN, 11));
        
        // Double-click to search from history
        historyList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int index = historyList.locationToIndex(e.getPoint());
                    if (index >= 0) {
                        WeatherSearch search = searchHistory.get(index);
                        cityInputField.setText(search.city);
                        searchWeather();
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(historyList);
        scrollPane.setPreferredSize(new Dimension(200, 0));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Searches for weather information based on user input
     * Implements error handling as per assignment requirements
     */
    private void searchWeather() {
        String city = cityInputField.getText().trim();
        
        // Input validation
        if (city.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a city name",
                "Input Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // Fetch current weather
            String weatherData = fetchWeatherData(city);
            if (weatherData != null) {
                displayWeatherData(weatherData, city);
                
                // Fetch forecast
                String forecastData = fetchForecastData(city);
                if (forecastData != null) {
                    displayForecast(forecastData);
                }
                
                // Add to history
                addToHistory(city);
                updateBackground();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error fetching weather data: " + ex.getMessage(),
                "API Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Fetches current weather data from OpenWeatherMap API
     * @param city The city name to search for
     * @return JSON string containing weather data
     */
    private String fetchWeatherData(String city) {
        try {
            String urlString = BASE_URL + "?q=" + city + "&appid=" + API_KEY + "&units=metric";
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            
            int responseCode = conn.getResponseCode();
            
            if (responseCode == 404) {
                JOptionPane.showMessageDialog(this,
                    "City not found. Please check the spelling and try again.",
                    "City Not Found",
                    JOptionPane.WARNING_MESSAGE);
                return null;
            } else if (responseCode != 200) {
                throw new RuntimeException("HTTP Response Code: " + responseCode);
            }
            
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder content = new StringBuilder();
            
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }
            
            in.close();
            conn.disconnect();
            
            return content.toString();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Failed to connect to weather service: " + e.getMessage(),
                "Connection Error",
                JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    /**
     * Fetches forecast data from OpenWeatherMap API
     * @param city The city name to search for
     * @return JSON string containing forecast data
     */
    private String fetchForecastData(String city) {
        try {
            String urlString = FORECAST_URL + "?q=" + city + "&appid=" + API_KEY + "&units=metric&cnt=24";
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder content = new StringBuilder();
            
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }
            
            in.close();
            conn.disconnect();
            
            return content.toString();
            
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Displays weather data in the GUI
     * @param jsonData JSON string containing weather information
     * @param city City name for display
     */
    private void displayWeatherData(String jsonData, String city) {
        try {
            JSONObject json = new JSONObject(jsonData);
            
            // Extract weather data
            JSONObject main = json.getJSONObject("main");
            currentTemp = main.getDouble("temp");
            double humidity = main.getDouble("humidity");
            
            JSONObject wind = json.getJSONObject("wind");
            currentWindSpeed = wind.getDouble("speed");
            
            JSONArray weatherArray = json.getJSONArray("weather");
            JSONObject weather = weatherArray.getJSONObject(0);
            String condition = weather.getString("main");
            String description = weather.getString("description");
            
            // Update GUI components
            String tempUnit = isCelsius ? "°C" : "°F";
            double displayTemp = isCelsius ? currentTemp : celsiusToFahrenheit(currentTemp);
            
            temperatureLabel.setText(String.format("%.1f %s", displayTemp, tempUnit));
            conditionLabel.setText(capitalizeWords(description) + " in " + city);
            humidityLabel.setText("\uD83D\uDCA7 Humidity: " + (int)humidity + "%");
            
            String windUnit = isCelsius ? "m/s" : "mph";
            double displayWind = isCelsius ? currentWindSpeed : currentWindSpeed * 2.237;
            windSpeedLabel.setText(String.format("\uD83D\uDCA8 Wind Speed: %.1f %s", displayWind, windUnit));
            
            // Set weather icon based on condition
            weatherIconLabel.setText(getWeatherIcon(condition));
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error parsing weather data: " + e.getMessage(),
                "Data Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Displays forecast information in the forecast area
     * @param jsonData JSON string containing forecast data
     */
    private void displayForecast(String jsonData) {
        try {
            JSONObject json = new JSONObject(jsonData);
            JSONArray list = json.getJSONArray("list");
            
            StringBuilder forecast = new StringBuilder();
            forecast.append(String.format("%-20s %-10s %-15s %-10s\n", 
                "Date/Time", "Temp", "Condition", "Humidity"));
            forecast.append("-".repeat(70) + "\n");
            
            // Display forecast for next 3 days (every 8th entry = 24 hours)
            for (int i = 0; i < Math.min(list.length(), 24); i += 8) {
                JSONObject item = list.getJSONObject(i);
                
                String dateTime = item.getString("dt_txt");
                JSONObject main = item.getJSONObject("main");
                double temp = main.getDouble("temp");
                int humidity = main.getInt("humidity");
                
                JSONArray weatherArray = item.getJSONArray("weather");
                String condition = weatherArray.getJSONObject(0).getString("main");
                
                String tempUnit = isCelsius ? "°C" : "°F";
                double displayTemp = isCelsius ? temp : celsiusToFahrenheit(temp);
                
                forecast.append(String.format("%-20s %-10s %-15s %-10s\n",
                    dateTime.substring(0, 16),
                    String.format("%.1f%s", displayTemp, tempUnit),
                    condition,
                    humidity + "%"));
            }
            
            forecastArea.setText(forecast.toString());
            
        } catch (Exception e) {
            forecastArea.setText("Error loading forecast data");
        }
    }
    
    /**
     * Returns appropriate emoji icon for weather condition
     * Uses Unicode escape sequences for Windows compatibility
     * @param condition Weather condition string
     * @return Unicode character representing the weather
     */
    private String getWeatherIcon(String condition) {
        switch (condition.toLowerCase()) {
            case "clear":
                return "\u2600"; // Sun
            case "clouds":
                return "\u2601"; // Cloud
            case "rain":
            case "drizzle":
                return "\uD83C\uDF27"; // Rain cloud
            case "thunderstorm":
                return "\u26C8"; // Thunder cloud
            case "snow":
                return "\u2744"; // Snowflake
            case "mist":
            case "fog":
                return "\uD83C\uDF2B"; // Fog
            default:
                return "\uD83C\uDF24"; // Sun behind cloud
        }
    }
    
    /**
     * Adds a city search to the history list
     * @param city City name to add
     */
    private void addToHistory(String city) {
        WeatherSearch search = new WeatherSearch(city);
        searchHistory.add(0, search); // Add to beginning
        historyModel.add(0, search.toString());
        
        // Limit history to 10 items
        if (searchHistory.size() > 10) {
            searchHistory.remove(10);
            historyModel.remove(10);
        }
    }
    
    /**
     * Converts temperature units between Celsius and Fahrenheit
     */
    private void convertUnits() {
        String selected = (String) unitSelector.getSelectedItem();
        isCelsius = selected.equals("Celsius");
        
        // Update display if we have data
        if (currentTemp != 0) {
            String tempUnit = isCelsius ? "°C" : "°F";
            double displayTemp = isCelsius ? currentTemp : celsiusToFahrenheit(currentTemp);
            temperatureLabel.setText(String.format("%.1f %s", displayTemp, tempUnit));
            
            String windUnit = isCelsius ? "m/s" : "mph";
            double displayWind = isCelsius ? currentWindSpeed : currentWindSpeed * 2.237;
            windSpeedLabel.setText(String.format("\uD83D\uDCA8 Wind Speed: %.1f %s", displayWind, windUnit));
            
            // Re-fetch to update forecast
            String city = cityInputField.getText().trim();
            if (!city.isEmpty()) {
                String forecastData = fetchForecastData(city);
                if (forecastData != null) {
                    displayForecast(forecastData);
                }
            }
        }
    }
    
    /**
     * Converts Celsius to Fahrenheit
     * @param celsius Temperature in Celsius
     * @return Temperature in Fahrenheit
     */
    private double celsiusToFahrenheit(double celsius) {
        return (celsius * 9/5) + 32;
    }
    
    /**
     * Capitalizes each word in a string
     * @param str Input string
     * @return Capitalized string
     */
    private String capitalizeWords(String str) {
        String[] words = str.split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.length() > 0) {
                result.append(Character.toUpperCase(word.charAt(0)))
                      .append(word.substring(1))
                      .append(" ");
            }
        }
        return result.toString().trim();
    }
    
    /**
     * Updates background color based on time of day
     * Implements dynamic background requirement
     */
    private void updateBackground() {
        int hour = LocalDateTime.now().getHour();
        Color backgroundColor;
        
        if (hour >= 6 && hour < 12) {
            // Morning - Light blue
            backgroundColor = new Color(135, 206, 250);
        } else if (hour >= 12 && hour < 18) {
            // Afternoon - Sky blue
            backgroundColor = new Color(100, 149, 237);
        } else if (hour >= 18 && hour < 21) {
            // Evening/Sunset - Orange/pink
            backgroundColor = new Color(255, 160, 122);
        } else {
            // Night - Dark blue
            backgroundColor = new Color(25, 25, 112);
        }
        
        mainPanel.setBackground(backgroundColor);
    }
    
    /**
     * Main method to launch the application
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        // Use system look and feel for better appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Launch GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new WeatherApp());
    }
}