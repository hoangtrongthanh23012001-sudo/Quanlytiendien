package vn.trongthanh.quanlytiendien;

final class CustomerSession {
    private final String customerCode;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String role;

    CustomerSession(String customerCode, String fullName, String email, String phone, String role) {
        this.customerCode = customerCode;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    String getCustomerCode() {
        return customerCode;
    }

    String getFullName() {
        return fullName;
    }

    String getEmail() {
        return email;
    }

    String getPhone() {
        return phone;
    }

    String getRole() {
        return role;
    }

    boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }
}
