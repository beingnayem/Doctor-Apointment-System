import java.io.Serializable;

public class Patient implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String name;
    private int age;

    public Patient(String id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    public String getId() { 
        return id; 
    }

    public String getName() { 
        return name; 
    }

    public int getAge() { 
        return age; 
    }

    public void setName(String name) { 
        this.name = name; 
    }
    
    public void setAge(int age) { 
        this.age = age; 
    }

    @Override
    public String toString() {
        return name + " (ID:" + id + ", " + age + "y)";
    }
}
