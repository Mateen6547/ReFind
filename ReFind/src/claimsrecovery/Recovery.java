/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package claimsrecovery;

/**
 *
 * @author mateen
 *Represents the final handling of an item that has not been claimed.
 * Undamaged items can be sent for handover/reuse; damaged items for recycling.
 * Recovery IDs use the format R1, R2, R3 and item IDs use the found item format F1, F2, F3.
 */
// Inherits from ClaimRecord and implements Trackable.

import java.io.Serializable;

// Represents what happens to an item nobody claimed.
// Undamaged items go to reuse. Damaged items go to recycling.
public class Recovery implements Serializable, Trackable {
    // The version number is 2 because the ID fields are now Strings instead of integers.
    private static final long serialVersionUID = 2L;

    // The enum lists the two possible routes for an unclaimed item.
    public enum Destination {
        HANDOVER_FOR_REUSE, RECYCLING
    }

    // The recovery ID uniquely identifies this record, for example R1.
    private final String recoveryId;
    // The item ID links this record to the found item, for example F1.
    private final String itemId;
    // The condition is stored in lower case as either damaged or undamaged.
    private final String itemCondition;
    // The destination and note are worked out from the condition when the object is created.
    private final Destination destination;
    private final String handlingNote;

    /**
     * The constructor validates the details and then decides the destination.
     * The destination is not chosen by the user, because it follows directly
     * from the condition of the item.
     */
    public Recovery(String recoveryId, String itemId, String itemCondition) {
        // The recovery ID must be the letter R followed by a number, for example R1.
        if (recoveryId == null || !recoveryId.trim().toUpperCase().matches("R\\d{1,9}")) {
            throw new IllegalArgumentException("Recovery ID must look like R1, R2, R3.");
        }
        // The item ID must be a found item ID, which is the letter F followed by a number.
        if (itemId == null || !itemId.trim().toUpperCase().matches("F\\d{1,9}")) {
            throw new IllegalArgumentException("Item ID must be a found item ID such as F1.");
        }
        // The condition must be supplied before it can be checked.
        if (itemCondition == null || itemCondition.trim().isEmpty()) {
            throw new IllegalArgumentException("Item condition cannot be empty.");
        }

        // The condition is converted to lower case so that Damaged and damaged are treated the same.
        String normalized = itemCondition.trim().toLowerCase();
        if (!normalized.equals("damaged") && !normalized.equals("undamaged")) {
            throw new IllegalArgumentException("Condition must be damaged or undamaged.");
        }

        // The IDs are stored in upper case so that r1 and R1 are treated as the same ID.
        this.recoveryId = recoveryId.trim().toUpperCase();
        this.itemId = itemId.trim().toUpperCase();
        this.itemCondition = normalized;
        // The destination depends on the condition: undamaged for reuse, damaged for recycling.
        this.destination = normalized.equals("undamaged")
                ? Destination.HANDOVER_FOR_REUSE : Destination.RECYCLING;
        // The note explains the destination in a sentence that the user can read.
        this.handlingNote = normalized.equals("undamaged")
                ? "Suitable for handover, donation or reuse."
                : "Directed towards recycling or responsible disposal.";
    }

    // The getter returns the recovery ID. No setter exists because the ID must not change.
    public String getRecoveryId() {
        return recoveryId;
    }

    // The getter returns the ID of the found item that this record refers to.
    public String getItemId() {
        return itemId;
    }

    // The getter returns the condition as lower case text.
    public String getItemCondition() {
        return itemCondition;
    }

    // The getter returns the route chosen for the item.
    public Destination getDestination() {
        return destination;
    }

    // The getter returns the sentence that explains the route.
    public String getHandlingNote() {
        return handlingNote;
    }

    // Implementation of the Trackable interface.
    // The method gives the summary that is shown on the tracking tab.
    @Override
    public String getTrackingDetails() {
        return "Recovery " + recoveryId + " for item " + itemId
                + " | " + itemCondition + " | Destination: " + destination;
    }

    // The toString method adds the handling note to the tracking summary.
    @Override
    public String toString() {
        return getTrackingDetails() + " | " + handlingNote;
    }
}
