package refind.lostitems;

import java.util.ArrayList;

/*
 * ReFind - Lost and Found & Resource Recovery System
 * Section 1: Lost Item Management
 */

/**
 * LostItemManager stores every lost-item report in an ArrayList of LostItem
 * objects and provides the add, search, update, delete and display operations.
 *
 * @author [Your Name]
 */
public class LostItemManager {

    // Attributes
    private ArrayList<LostItem> lostItems;   // ArrayList of LostItem objects
    private int nextItemId;                  // used to give each report a unique ID


    // Constructor
    public LostItemManager() {
        lostItems = new ArrayList<>();
        nextItemId = 1001;
        loadSampleData();
    }


    /** Returns a new unique item ID (1001, 1002, 1003 ...). */
    public int generateItemId() {
        return nextItemId++;
    }

    /** Adds a new lost-item report to the ArrayList. */
    public void addLostItem(LostItem item) {
        lostItems.add(item);
    }

    /** Returns the first report whose item name matches (ignoring case), or null. */
    public LostItem searchLostItem(String itemName) {
        for (LostItem item : lostItems) {
            if (item.getItemName().equalsIgnoreCase(itemName.trim())) {
                return item;
            }
        }
        return null;
    }

    /**
     * Returns every report whose item name, category or location contains the keyword.
     * An empty keyword returns all reports.
     */
    public ArrayList<LostItem> searchLostItems(String keyword) {
        ArrayList<LostItem> results = new ArrayList<>();
        String key = keyword.trim().toLowerCase();

        for (LostItem item : lostItems) {
            if (key.isEmpty()
                    || item.getItemName().toLowerCase().contains(key)
                    || item.getCategory().toLowerCase().contains(key)
                    || item.getLostLocation().toLowerCase().contains(key)) {
                results.add(item);
            }
        }
        return results;
    }

    /** Returns the report with the given ID, or null if it does not exist. */
    public LostItem findLostItemById(int itemId) {
        for (LostItem item : lostItems) {
            if (item.getItemId() == itemId) {
                return item;
            }
        }
        return null;
    }

    /** Replaces the stored report that has the same ID as the given item. */
    public void updateLostItem(LostItem item) {
        for (int i = 0; i < lostItems.size(); i++) {
            if (lostItems.get(i).getItemId() == item.getItemId()) {
                lostItems.set(i, item);
                return;
            }
        }
    }

    /** Deletes the report with the given ID. Returns true if a report was removed. */
    public boolean deleteLostItem(int itemId) {
        for (int i = 0; i < lostItems.size(); i++) {
            if (lostItems.get(i).getItemId() == itemId) {
                lostItems.remove(i);
                return true;
            }
        }
        return false;
    }

    /** Prints every report to the console. */
    public void displayLostItems() {
        System.out.println("---- Lost Item Reports (" + lostItems.size() + ") ----");
        for (LostItem item : lostItems) {
            System.out.println(item.printDetails());
            System.out.println();
        }
    }

    /** Returns the ArrayList of all reports. */
    public ArrayList<LostItem> getLostItems() {
        return lostItems;
    }


    /** Adds a few example reports so the app has data to show when it starts. */
    private void loadSampleData() {
        LostItem backpack = new LostItem(generateItemId(), "Black Backpack", "Bags & Wallets", "Black", "Nike",
                "Laptop pocket with a keyring attached", "Library", "02/11/2026", "aoife.k@email.com");

        LostItem phone = new LostItem(generateItemId(), "iPhone 13", "Electronics", "Blue", "Apple",
                "Clear case with a sticker on the back", "Canteen", "04/11/2026", "0871234567");
        phone.setStatus("Under Review");

        LostItem keys = new LostItem(generateItemId(), "House Keys", "Keys", "Silver", "",
                "Three keys on a red lanyard", "Car Park B", "05/11/2026", "j.murphy@email.com");
        keys.setStatus("Matched");

        addLostItem(backpack);
        addLostItem(phone);
        addLostItem(keys);
    }
}
