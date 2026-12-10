/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package claimsrecovery;

import java.io.Serializable;

// Abstract class cus we cannot create an object from it directly.
//Holds the details that every claim record shares.
public abstract class ClaimRecord implements Serializable {
     // version 2 because the ID fields are now Strings instead of integers.
    private static final long serialVersionUID = 2L;

    // Shared details //Int changed to String
    private String claimId; //C1
    private String itemId; //F1
    private String claimantName;

    // Constructor
     /**
     * The constructor validates the details before storing them.
     * An IllegalArgumentException is thrown when any value is invalid, so an
     * incorrect record can never be created.
     */
    public ClaimRecord(String claimId, String itemId, String claimantName) {
        // The claim ID must be the letter C followed by a number, for example C1.
        if (claimId == null || !claimId.trim().toUpperCase().matches("C\\d{1,9}")) {
            throw new IllegalArgumentException("Claim ID must look like C1, C2, C3.");
        }
        // The item ID must be a found item ID, which is the letter F followed by a number.
        // This prevents a claim from being made against a lost item such as L1.
        if (itemId == null || !itemId.trim().toUpperCase().matches("F\\d{1,9}")) {
            throw new IllegalArgumentException("Item ID must be a found item ID such as F1.");
        }
        // The claimant name must contain at least one visible character.
        if (claimantName == null || claimantName.trim().isEmpty()) {
            throw new IllegalArgumentException("Claimant name cannot be empty.");
        }
        // The IDs are stored in upper case so that c1 and C1 are treated as the same ID.
        this.claimId = claimId.trim().toUpperCase();
        this.itemId = itemId.trim().toUpperCase();
        // The name is trimmed so that extra spaces are not stored.
        this.claimantName = claimantName.trim();
    }

    // The getter returns the claim ID. No setter exists because the ID must not change.
    public String getClaimId() {
        return claimId;
    }

    // The getter returns the ID of the found item that this claim refers to.
    public String getItemId() {
        return itemId;
    }

    // The getter returns the name of the person who made the claim.
    public String getClaimantName() {
        return claimantName;
    }

    // Subclasses must provide their own description of the record.
    public abstract String getRecordDetails();

    // Subclasses must also report their current status as text.
    public abstract String getStatus();
}
