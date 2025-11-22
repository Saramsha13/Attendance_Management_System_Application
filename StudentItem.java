package com.example.attendancemanagementsystem;

public class StudentItem {

    private int id;
    private String firebaseKey;
    private String rollNo;
    private String name;
    private String className;
    private boolean isPresent;
    private boolean isSelected; // For update screen checkbox selection

    // Full constructor (used in update screens)
    public StudentItem(int id, String rollNo, String name, String className, boolean isPresent) {
        this.id = id;
        this.rollNo = rollNo;
        this.name = name;
        this.className = className;
        this.isPresent = isPresent;
        this.isSelected = false;
    }

    // Constructor without attendance (used in view or class listing)
    public StudentItem(int id, String rollNo, String name, String className) {
        this(id, rollNo, name, className, false);
    }

    // ----- Getters -----

    public int getId() { return id; }
    public String getRoll() { return rollNo; }
    public String getName() { return name; }
    public String getClassName() { return className; }
    public boolean isPresent() { return isPresent; }
    public boolean isSelected() { return isSelected; }

    public String getFirebaseKey() { return firebaseKey; }
    public void setFirebaseKey(String key) { this.firebaseKey = key; }
    // ----- Setters -----

    public void setId(int id) { this.id = id; }
    public void setRoll(String rollNo) { this.rollNo = rollNo; }
    public void setName(String name) { this.name = name; }
    public void setClassName(String className) { this.className = className; }
    public void setPresent(boolean present) { this.isPresent = present; }
    public void setSelected(boolean selected) { this.isSelected = selected; }

    // ----- Utility -----

    @Override
    public String toString() {
        return "StudentItem{" +
                "id=" + id +
                ", rollNo='" + rollNo + '\'' +
                ", name='" + name + '\'' +
                ", className='" + className + '\'' +
                ", isPresent=" + isPresent +
                ", isSelected=" + isSelected +
                '}';
    }
}
