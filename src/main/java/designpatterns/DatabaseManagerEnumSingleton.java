package designpatterns;

import java.sql.Connection;

//Industry Standard for Singleton
public enum DatabaseManagerEnumSingleton {
    INSTANCE; // This is the ONLY instance

    private Connection connection;

    DatabaseManagerEnumSingleton() {
        // Constructor is called only once by the JVM
        System.out.println("Connecting to Database...");
    }

    public void executeQuery(String sql) {
        System.out.println("Executing: " + sql);
    }

    class Test{
        public static void main(String[] args){
            DatabaseManagerEnumSingleton.INSTANCE.executeQuery("Select * from ...");
        }
    }
}



