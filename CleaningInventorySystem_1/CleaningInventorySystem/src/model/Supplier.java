package model;

public class Supplier extends BaseEntity implements Exportable {
    private String supplierName;
    private String contactPerson;
    private String phone;
    private String email;
    private String address;

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public String toString() { return supplierName; }

    @Override
    public String[] csvHeaders() {
        return new String[]{"ID", "Supplier Name", "Contact Person", "Phone", "Email", "Address"};
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{String.valueOf(getId()), supplierName, contactPerson, phone, email, address};
    }
}
