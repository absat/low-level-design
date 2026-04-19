package designpatterns.observer;

public class Test {

    public static void main() {

        PhoneDisplay phoneDisplay = new PhoneDisplay();
        TVDisplay tvDisplay = new TVDisplay();

        WeatherStation weatherStation = new WeatherStation();
        weatherStation.addObserver(phoneDisplay);
        weatherStation.addObserver(tvDisplay);
        weatherStation.setWeather("30.0 C");

        weatherStation.removeObserver(tvDisplay);
        weatherStation.setWeather("31.0 C");

    }
}
