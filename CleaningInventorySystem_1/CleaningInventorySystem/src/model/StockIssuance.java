package model;

import java.time.LocalDateTime;

public class StockIssuance extends BaseEntity implements Exportable {
    private int materialId;
    private int cleanerId;
    private int userId;
    private int quantityIssued;
    private LocalDateTime issuanceDate;
    private String purpose;
    private String status; // "Issued" or "Returned"

    // Populated by joins, for display only
    private String materialName;
    private String cleanerName;
    private String issuedByUsername;

    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }

    public int getCleanerId() { return cleanerId; }
    public void setCleanerId(int cleanerId) { this.cleanerId = cleanerId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getQuantityIssued() { return quantityIssued; }
    public void setQuantityIssued(int quantityIssued) { this.quantityIssued = quantityIssued; }

    public LocalDateTime getIssuanceDate() { return issuanceDate; }
    public void setIssuanceDate(LocalDateTime issuanceDate) { this.issuanceDate = issuanceDate; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }

    public String getCleanerName() { return cleanerName; }
    public void setCleanerName(String cleanerName) { this.cleanerName = cleanerName; }

    public String getIssuedByUsername() { return issuedByUsername; }
    public void setIssuedByUsername(String issuedByUsername) { this.issuedByUsername = issuedByUsername; }

    @Override
    public String toString() {
        return materialName + " x" + quantityIssued + " -> " + cleanerName;
    }

    @Override
    public String[] csvHeaders() {
        return new String[]{"ID", "Material", "Cleaner", "Quantity", "Date", "Purpose", "Status", "Issued By"};
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{
                String.valueOf(getId()), materialName, cleanerName, String.valueOf(quantityIssued),
                issuanceDate == null ? "" : issuanceDate.toString(), purpose, status, issuedByUsername
        };
    }
}
