package designpatterns.strategy;

public class SortingContext{
    private SortingStrategy sortingStrategy;

    public SortingContext(SortingStrategy sortingStrategy){
        this.sortingStrategy = sortingStrategy;
    }

    public void setSortingStrategy(SortingStrategy sortingStrategy){
        this.sortingStrategy = sortingStrategy;
    }

    public void sort(int[] arr){
        sortingStrategy.sort(arr);
    }

    public static void main(){
        int[] a = new int[]{9,0,8};
        new SortingContext(new BubbleSortStrategy()).sort(a);
        System.out.println(a[0]);
    }
}
