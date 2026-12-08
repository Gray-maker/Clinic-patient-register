package ke.ac.dkut.clinicregister;

public class Patient {
    private String patientId, fullName, gender, phone, ward;
    private int age;
    private boolean admitted;

    public Patient() { }

    public Patient(String patientId, String fullName, String gender, int age,
                   String phone, String ward, boolean admitted) {
        this.patientId = patientId; this.fullName = fullName; this.gender = gender;
        this.age = age; this.phone = phone; this.ward = ward; this.admitted = admitted;
    }
    public String getPatientId() { return patientId; }
    public void setPatientId(String value) { patientId = value; }
    public String getFullName() { return fullName; }
    public void setFullName(String value) { fullName = value; }
    public String getGender() { return gender; }
    public void setGender(String value) { gender = value; }
    public int getAge() { return age; }
    public void setAge(int value) { age = value; }
    public String getPhone() { return phone; }
    public void setPhone(String value) { phone = value; }
    public String getWard() { return ward; }
    public void setWard(String value) { ward = value; }
    public boolean isAdmitted() { return admitted; }
    public void setAdmitted(boolean value) { admitted = value; }
}
