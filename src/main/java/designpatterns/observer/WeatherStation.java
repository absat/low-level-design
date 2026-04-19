package designpatterns.observer;

import java.util.*;

public class WeatherStation implements Subject {
    String weather;
    List<Observer> observerList = new ArrayList<>();

    @Override
    public void addObserver(Observer observer){
        observerList.add(observer);
    }

    @Override
    public void removeObserver(Observer observer){
        observerList.remove(observer);
    }

    @Override
    public void notifyObservers(){
        observerList.forEach(a -> a.update(weather));
    }
    public void setWeather(String weather){
        this.weather = weather;
        notifyObservers();
    }
}
