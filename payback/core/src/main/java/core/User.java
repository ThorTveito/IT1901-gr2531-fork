package core;

/**
 * Represents a single User in a Pool.
 */
public class User {

  String name;
  String id;

  /**
   * Constructor for creating a new User.
   * 
   * @param id the id of the user
   * @param name the name of the user
   * 
   */
  public User(String id, String name) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("Id cannot be null or blank");
    }

    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Name cannot be null or blank");
    }

    this.id = id;
    this.name = name;
  }

  /**
   * Default constructor for Jackson deserialization.
   */
  public User() {
  }

  public String getName() {
    return name;
  }

  public String getId() {
    return id;
  }

  public void setName(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Name cannot be null or blank");
    }
    this.name = name;
  }

  public void setId(String id) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("Id cannot be null or blank");
    }
    this.id = id;
  }
}
