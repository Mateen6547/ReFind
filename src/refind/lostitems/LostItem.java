package refind.lostitems;

/*
 * ReFind - Lost and Found & Resource Recovery System
 * Section 1: Lost Item Management
 */

/**
 * LostItem is an instantiable class: every lost-item report the user submits
 * is stored as its own LostItem object, holding the details of one lost belonging.
 *
 * @author [Your Name]
 */
public class LostItem {

    // Attributes
    private int itemId;
    private String itemName;
    private String category;
    private String colour;
    private String brand;
    private String description;
    private String lostLocation;
    private String dateLost;
    private String contactInfo;
    private String status;


    // Constructors
    public LostItem() {
        this.status = "Reported";
    }

    public LostItem(int itemId, String itemName, String category, String colour, String brand,
                    String description, String lostLocation, String dateLost, String contactInfo) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.category = category;
        this.colour = colour;
        this.brand = brand;
        this.description = description;
        this.lostLocation = lostLocation;
        this.dateLost = dateLost;
        this.contactInfo = contactInfo;
        this.status = "Reported";   // every new report starts as "Reported"
    }


    // Getter methods
    public int getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public String getCategory() {
        return category;
    }

    public String getColour() {
        return colour;
    }

    public String getBrand() {
        return brand;
    }

    public String getDescription() {
        return description;
    }

    public String getLostLocation() {
        return lostLocation;
    }

    public String getDateLost() {
        return dateLost;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public String getStatus() {
        return status;
    }


    // Setter methods
    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setColour(String colour) {
        this.colour = colour;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLostLocation(String lostLocation) {
        this.lostLocation = lostLocation;
    }

    public void setDateLost(String dateLost) {
        this.dateLost = dateLost;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    // Display item details
    public String printDetails() {
        return "Item ID: " + itemId
                + "\nItem Name: " + itemName
                + "\nCategory: " + category
                + "\nColour: " + colour
                + "\nBrand: " + brand
                + "\nDescription: " + description
                + "\nLost Location: " + lostLocation
                + "\nDate Lost: " + dateLost
                + "\nContact Info: " + contactInfo
                + "\nStatus: " + status;
    }
}
