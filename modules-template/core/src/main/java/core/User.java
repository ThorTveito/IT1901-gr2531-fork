package core;

public class User {

  String name;
  String id;

    public User(String id, String name) {
      this.id = id;
      this.name = name;
    }

    public String getName() {
        return name;
    }


    public String getId() {
        return id;
    } 
}
