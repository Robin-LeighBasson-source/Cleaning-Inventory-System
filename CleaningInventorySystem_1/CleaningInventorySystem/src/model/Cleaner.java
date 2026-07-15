package model;

import java.time.LocalDate;

public class Cleaner extends BaseEntity implements Exportable {
    private String firstName;
    private String lastName;
    private String employeeId;
    private String department;
    private String phone;
    private String email;
    private LocalDate hireDate;
    private boolean active = true;

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getFullName() { return firstName + " " + lastName; }

    @Override
    public String toString() {
        return getFullName() + " (" + employeeId + ")";
    }

    @Override
    public String[] csvHeaders() {
        return new String[]{"ID", "Employee ID", "First Name", "Last Name", "Department", "Phone", "Email", "Hire Date", "Active"};
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{
                String.valueOf(getId()), employeeId, firstName, lastName, department, phone, email,
                hireDate == null ? "" : hireDate.toString(), active ? "Yes" : "No"
        };
    }
}
