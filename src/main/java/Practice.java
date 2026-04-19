import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

class RunThread implements Runnable {
    @Override
    public void run(){
        System.out.println(Thread.currentThread().getName()+" is running");
    }
}

class Counter {
    private int counter=0;
    private final Object lock = new Object();

    private final ReentrantLock reentrantLock = new ReentrantLock();

//    public void incrementCounter(){
//        synchronized(lock){
//            counter++;
//        }
//    }
//
//    public int getCounter(){
//        synchronized(lock){
//            return counter;
//        }
//    }

    public void incrementCounter(){
        reentrantLock.lock();
        try{
            counter++;
        } finally {
            reentrantLock.unlock();
        }
    }

    public int getCounter(){
        reentrantLock.lock();
        try{
            return counter;
        } finally {
            reentrantLock.unlock();
        }
    }
}

public class Practice {
    static Map<String,Integer> map = new HashMap<>();
    public static void main(String[] args){
        map.put("a",1);
        map.put("b",1);
        map.put("c",2);
        map.put("d",5);


        System.out.println(map.entrySet().stream()
                .filter(a -> a.getValue()<10)
                .sorted((a,b) -> {
                    int compareVal = b.getValue() - a.getValue();
                    if(compareVal!=0) return compareVal;
                    return a.getKey().compareTo(b.getKey());
                })
                .map(v -> v.getKey())
                .collect(Collectors.joining(", ")));


        RunThread r = new RunThread();
        Thread t = new Thread(r);
        Thread t1 = new Thread(r);

        t.start();
        t1.start();
        try{
            t.join();
            t1.join();
        } catch (InterruptedException ex){
            System.out.println("Thread interrupt ex");
        }

        Counter counter = new Counter();
        Runnable task = () -> {
            for(int i=0;i<1000;i++){
                counter.incrementCounter();
            }
        };

        t = new Thread(task);
        t1 = new Thread(task);

//        try{
//            t.start();
//            t1.start();
//            t.join();
//            t1.join();
//        } catch (InterruptedException ex){
//            System.out.println("Thread interrupt ex");
//        }

        System.out.println(counter.getCounter());

        //Executor Service
        ExecutorService executorService = Executors.newFixedThreadPool(2 );
        Runnable task2 = () -> {
            for(int i=0;i<1000;i++){
                counter.incrementCounter();
            }
        };
        executorService.submit(task2);
        executorService.submit(task2);
        executorService.shutdown();
        try {
            // Wait up to 1 minute for existing tasks to finish
            if (executorService.awaitTermination(1, java.util.concurrent.TimeUnit.MINUTES)) {
                System.out.println("Final Counter: " + counter.getCounter()); // Now it will be 2000!
            }
        } catch (InterruptedException e) {
            System.out.println("Interrupted while waiting");
        }
    }


}
