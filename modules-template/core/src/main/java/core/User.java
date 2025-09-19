package core;

/**
 * Represents a User in the pool.
 */
public class User {

  String name;
  String id;

  /**
   * Constructor for the User class.
   *
   * @param id - the id of the user
   * @param name - the name of the user
   */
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
