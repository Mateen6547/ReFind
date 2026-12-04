/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package claimsrecovery;

import java.io.*;
import java.util.ArrayList;

/**
 * Controls claim and recovery records.
 * Uses ArrayLists for object storage and serialisation for file reading/writing.
 * Claim IDs (C1, C2) and recovery IDs (R1, R2) are generated automatically.
 * @author: mateen
 */
public class ClaimsRecovery {
    // The data file stores both lists, so the records are still available after the program closes.
    private static final String DATA_FILE = "refind_claims_recovery.dat";

    // The lists hold every claim and recovery record while the program is running.
    private ArrayList<Claim> claims;
    private ArrayList<Recovery> recoveries;

    // The counters hold the number that the next generated ID will use.
    private int nextClaimNumber = 1;
    private int nextRecoveryNumber = 1;

    /**
     * The constructor creates empty lists, loads any saved records and then
     * sets the counters, so new IDs continue from the last saved ID.
     */
    public ClaimsRecovery() {
        claims = new ArrayList<Claim>();
        recoveries = new ArrayList<Recovery>();
        loadFromFile();
        updateCounters();
    }

    // The counters restart after the highest saved ID so that a restart never reuses an ID.
    private void updateCounters() {
        for (Claim claim : claims) {
            nextClaimNumber = Math.max(nextClaimNumber, numberPart(claim.getClaimId()) + 1);
        }
        for (Recovery recovery : recoveries) {
            nextRecoveryNumber = Math.max(nextRecoveryNumber, numberPart(recovery.getRecoveryId()) + 1);
        }
    }

    // The method removes the leading letter from an ID such as C12 and returns 12.
    private int numberPart(String id) {
        return Integer.parseInt(id.substring(1));
    }

    // The method returns a copy of the list, so other classes cannot change the stored list directly.
    public ArrayList<Claim> getClaims() {
        return new ArrayList<Claim>(claims);
    }

    // The method returns a copy of the recovery list for the same reason.
    public ArrayList<Recovery> getRecoveries() {
        return new ArrayList<Recovery>(recoveries);
    }

    /**
     * The method creates a new claim and saves it.
     * The claim ID is generated here, so the caller only supplies the item
     * and claimant details.
     */
    public Claim addClaim(String itemId, String claimantName, String evidence) {
        String claimId = "C" + nextClaimNumber;
        // The duplicate check remains as a safety net in case the counter is ever wrong.
        if (findClaimById(claimId) != null) {
            throw new IllegalStateException("That claim ID already exists.");
        }
        // The Claim constructor validates the remaining details and throws an exception if any are invalid.
        Claim claim = new Claim(claimId, itemId, claimantName, evidence);
        claims.add(claim);
        // The counter only increases after the claim has been created successfully,
        // so an invalid entry does not use up an ID.
        nextClaimNumber++;
        saveToFile();
        return claim;
    }

    /**
     * The method deletes a claim and returns false if the claim does not exist.
     * An approved claim cannot be deleted, because it is the record of who
     * received the item.
     */
    public boolean deleteClaim(String claimId) {
        Claim claim = findClaimById(claimId);
        if (claim == null) {
            return false;
        }
        if (claim.getStatusValue() == Claim.Status.APPROVED) {
            throw new IllegalStateException("An approved claim cannot be deleted.");
        }
        claims.remove(claim);
        saveToFile();
        return true;
    }

    // The search ignores case, so c1 and C1 find the same claim.
    // The method returns null when no claim matches.
    public Claim findClaimById(String claimId) {
        for (Claim claim : claims) {
            if (claim.getClaimId().equalsIgnoreCase(claimId)) {
                return claim;
            }
        }
        return null;
    }

    // The method collects every claim that was made for one found item.
    public ArrayList<Claim> searchClaimsByItemId(String itemId) {
        ArrayList<Claim> matches = new ArrayList<Claim>();
        for (Claim claim : claims) {
            if (claim.getItemId().equalsIgnoreCase(itemId)) {
                matches.add(claim);
            }
        }
        return matches;
    }

    /**
     * The method approves a claim after checking that no other claim for the
     * same item has already been approved.
     */
    public void approveClaim(String claimId, String note) {
        Claim claim = findClaimById(claimId);
        if (claim == null) {
            throw new IllegalArgumentException("Claim not found.");
        }
        // Prevent two approved claims for the same item.
        for (Claim other : claims) {
            if (other.getItemId().equalsIgnoreCase(claim.getItemId())
                    && other.getStatusValue() == Claim.Status.APPROVED) {
                throw new IllegalStateException("Another claim for this item is already approved.");
            }
        }
        claim.approve(note);
        saveToFile();
    }

    // The method rejects a claim. The Claim class checks that the claim is still pending.
    public void rejectClaim(String claimId, String note) {
        Claim claim = findClaimById(claimId);
        if (claim == null) {
            throw new IllegalArgumentException("Claim not found.");
        }
        claim.reject(note);
        saveToFile();
    }

    /**
     * The method records the route for an item that nobody has claimed.
     * The recovery ID is generated here in the same way as the claim ID.
     * An item cannot be processed if it already has a recovery record or an
     * active claim.
     */
    public Recovery processUnclaimedItem(String itemId, String itemCondition) {
        // The first check stops the same item from being processed twice.
        for (Recovery existing : recoveries) {
            if (existing.getItemId().equalsIgnoreCase(itemId)) {
                throw new IllegalArgumentException("This item already has a recovery record.");
            }
        }
        // The second check stops an item with an approved or pending claim from being treated as unclaimed.
        for (Claim claim : claims) {
            if (claim.getItemId().equalsIgnoreCase(itemId)
                    && claim.getStatusValue() == Claim.Status.APPROVED) {
                throw new IllegalStateException("An approved claim exists. This item cannot be processed as unclaimed.");
            }
            if (claim.getItemId().equalsIgnoreCase(itemId)
                    && claim.getStatusValue() == Claim.Status.PENDING) {
                throw new IllegalStateException("A pending claim exists. Review it before processing this item.");
            }
        }

        Recovery recovery = new Recovery("R" + nextRecoveryNumber, itemId, itemCondition);
        recoveries.add(recovery);
        nextRecoveryNumber++;
        saveToFile();
        return recovery;
    }

    // The search ignores case, so r1 and R1 find the same recovery record.
    public Recovery findRecoveryById(String recoveryId) {
        for (Recovery recovery : recoveries) {
            if (recovery.getRecoveryId().equalsIgnoreCase(recoveryId)) {
                return recovery;
            }
        }
        return null;
    }

    // The method deletes a recovery record and returns false if it does not exist.
    public boolean deleteRecovery(String recoveryId) {
        Recovery recovery = findRecoveryById(recoveryId);
        if (recovery == null) {
            return false;
        }
        recoveries.remove(recovery);
        saveToFile();
        return true;
    }

    /**
     * Demonstrates polymorphism: both Claim and Recovery can be handled
     * through the Trackable interface.
     */
    public ArrayList<String> getAllTrackingDetails() {
        ArrayList<String> details = new ArrayList<String>();
        // Each claim is treated as a Trackable, so the loop does not need to know the exact class.
        for (Claim claim : claims) {
            Trackable record = claim;
            details.add(record.getTrackingDetails());
        }
        // Each recovery record is treated in the same way.
        for (Recovery recovery : recoveries) {
            Trackable record = recovery;
            details.add(record.getTrackingDetails());
        }
        return details;
    }

    // The method writes both lists to the data file using serialisation.
    // The try-with-resources block closes the file automatically, even if an error occurs.
    private void saveToFile() {
        try (ObjectOutputStream output = new ObjectOutputStream(
                new FileOutputStream(DATA_FILE))) {
            output.writeObject(claims);
            output.writeObject(recoveries);
        } catch (IOException e) {
            throw new IllegalStateException("Could not save ReFind records: " + e.getMessage(), e);
        }
    }

    // The method reads both lists back from the data file.
    // If the file is missing, the program starts with empty lists.
    // If the file cannot be read, the lists are reset and the error is printed
    // instead of crashing the program.
    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream input = new ObjectInputStream(
                new FileInputStream(file))) {
            claims = (ArrayList<Claim>) input.readObject();
            recoveries = (ArrayList<Recovery>) input.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            claims = new ArrayList<Claim>();
            recoveries = new ArrayList<Recovery>();
            System.err.println("Could not load saved ReFind records: " + e.getMessage());
        }
    }
}
}
