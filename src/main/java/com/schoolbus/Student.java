package com.schoolbus;

public class Student {
    private int studentId;
    private String name;
    private String className;
    private int busId;
    private String pickupStop;
    private String parentName;
    private String parentContact;

    public Student(int studentId, String name, String className, int busId,
                   String pickupStop, String parentName, String parentContact) {
        this.studentId = studentId;
        this.name = name;
        this.className = className;
        this.busId = busId;
        this.pickupStop = pickupStop;
        this.parentName = parentName;
        this.parentContact = parentContact;
    }

    public int getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getClassName() { return className; }
    public int getBusId() { return busId; }
    public String getPickupStop() { return pickupStop; }
    public String getParentName() { return parentName; }
    public String getParentContact() { return parentContact; }
}
