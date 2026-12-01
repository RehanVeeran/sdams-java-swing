package sdams.model;

public class Equipment implements Storable {

    public enum Status { ACTIVE, INACTIVE }

    private String equipmentId;
    private String name;
    private String category;
    private int quantity;
    private int minimumStock;
    private String location;
    private Status status;

    public Equipment(String equipmentId, String name, String category,
                     int quantity, int minimumStock, String location, Status status) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.minimumStock = minimumStock;
        this.location = location;
        this.status = status;
    }

    @Override
    public String getId() {
        return equipmentId;
    }

    @Override
    public String toFileString() {
        return equipmentId + "|" + clean(name) + "|" + clean(category) + "|"
                + quantity + "|" + minimumStock + "|" + clean(location) + "|"
                + status.name();
    }

    // a "|" or a line break inside a field would break the text file
    private String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("|", "/").replace("\n", " ").replace("\r", " ");
    }

    // used for the low-stock row highlighting and the stock report
    public boolean isLowStock() {
        return quantity < minimumStock;
    }

    public String getEquipmentId() { return equipmentId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public int getMinimumStock() { return minimumStock; }
    public String getLocation() { return location; }
    public Status getStatus() { return status; }

    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setMinimumStock(int minimumStock) { this.minimumStock = minimumStock; }
    public void setLocation(String location) { this.location = location; }
    public void setStatus(Status status) { this.status = status; }
}