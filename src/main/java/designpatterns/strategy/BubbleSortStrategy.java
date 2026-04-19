package designpatterns.strategy;

import java.util.Arrays;

public class BubbleSortStrategy implements SortingStrategy {
    @Override
    public void sort(int[] arr){
        Arrays.sort(arr);
    }
}
