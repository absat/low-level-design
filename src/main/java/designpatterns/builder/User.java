package designpatterns.builder;

public class User {
    // All fields are final for Immutability (Senior Pro Tip!)
    private final String firstName;
    private final String lastName;
    private final int age;
    private final String phone;

    // 1. Private constructor: Only the Builder can use it
    private User(UserBuilder builder) {
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.age = builder.age;
        this.phone = builder.phone;
    }

    // 2. The Inner Static Builder Class
    public static class UserBuilder {
        private String firstName;
        private String lastName;
        private int age;
        private String phone;

        public UserBuilder(String firstName, String lastName) {
            this.firstName = firstName;
            this.lastName = lastName;
        }

        public UserBuilder age(int age) {
            this.age = age;
            return this; // Return "this" to allow chaining
        }

        public UserBuilder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public User build() {
            return new User(this);
        }
    }

    @Override
    public String toString() {
        return "User: " + firstName + " " + lastName + ", Age: " + age;
    }

    public static void main(String[] args){
        User myUser = new User.UserBuilder("Abhishek", "Kumar") // Required fields
                .age(31)                                           // Optional
                .phone("999-999-9999")                             // Optional
                .build();                                          // Create the object

        System.out.println(myUser);
    }
}