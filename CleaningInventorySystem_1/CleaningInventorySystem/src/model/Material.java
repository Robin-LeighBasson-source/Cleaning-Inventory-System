package model;

import java.math.BigDecimal;

public class Material extends BaseEntity implements Exportable {
    private String materialName;
    private String description;
    private String category;
    private int quantity;
    private int reorderLevel;
    private String unit;
    private BigDecimal unitCost = BigDecimal.ZERO;
    private int supplierId;
    private String supplierName; // populated by join, for display only

    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost == null ? BigDecimal.ZERO : unitCost; }

    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    /** Business rule check used across UI and service layer. */
    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }

    public BigDecimal getStockValue() {
        return unitCost.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String toString() {
        return materialName + " (" + quantity + " " + unit + ")";
    }

    @Override
    public String[] csvHeaders() {
        return new String[]{"ID", "Material", "Category", "Quantity", "Reorder Level", "Unit", "Unit Cost", "Stock Value", "Supplier", "Status"};
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{
                String.valueOf(getId()), materialName, category, String.valueOf(quantity),
                String.valueOf(reorderLevel), unit, unitCost.toPlainString(),
                getStockValue().toPlainString(), supplierName == null ? "" : supplierName,
                isLowStock() ? "LOW STOCK" : "OK"
        };
    }
}
