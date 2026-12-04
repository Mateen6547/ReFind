/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package claimsrecovery;

/**
* @author mateen
 *Represents a user's claim for a found item.
 * A new claim always starts as PENDING and can then be approved, rejected or cancelled.
 *Inherits common information from ClaimRecord and implements Trackable.
*/
public class Claim extends ClaimRecord implements Trackable {
    // The version number is 2 because the parent class now stores Strings for its IDs.
    private static final long serialVersionUID = 2L;

    // The enum lists the only states that a claim can be in, which prevents invalid status text.
    public enum Status {
        PENDING, APPROVED, REJECTED, CANCELLED
    }

    // The evidence is final because it is supplied once, when the claim is submitted.
    private final String ownershipEvidence;
    // The status and decision note change when a reviewer makes a decision.
    private Status status;
    private String decisionNote;

    /**
     * The constructor creates a new pending claim.
     * The claim ID and item ID are validated by the parent class, and the
     * ownership evidence is validated here.
     */
    public Claim(String claimId, String itemId, String claimantName,
                 String ownershipEvidence) {
        // The call to super passes the shared details to ClaimRecord for validation.
        super(claimId, itemId, claimantName);
// The evidence must not be empty, because it is the basis for the review decision.
        if (ownershipEvidence == null || ownershipEvidence.trim().isEmpty()) {
            throw new IllegalArgumentException("Ownership evidence cannot be empty.");
        }

        this.ownershipEvidence = ownershipEvidence.trim();
        // Every new claim starts as pending until a reviewer decides on it.
        this.status = Status.PENDING;
        this.decisionNote = "Awaiting review";
    }

    // The getter returns the evidence that the claimant provided.
    public String getOwnershipEvidence() {
        return ownershipEvidence;
    }

    // The getter returns the status as an enum value, which allows safe comparisons in other classes.
    public Status getStatusValue() {
        return status;
    }
    
    // The getter returns the reviewer's note, or the default text if no decision has been made.
    public String getDecisionNote() {
        return decisionNote;
    }

    /**
     * The method approves the claim and records the reviewer's note.
     * Only a pending claim can be approved, so a decision cannot be changed later.
     */
    public void approve(String note) {
        if (status != Status.PENDING) {
            throw new IllegalStateException("Only pending claims can be approved or rejected.");
        }
        status = Status.APPROVED;
        decisionNote = cleanNote(note, "Claim approved.");
    }
    
    /**
     * The method rejects the claim and records the reason given by the reviewer.
     * The same pending-only rule applies as for approval.
     */
    public void reject(String note) {
        if (status != Status.PENDING) {
            throw new IllegalStateException("Only pending claims can be approved or rejected.");
        }
        status = Status.REJECTED;
        decisionNote = cleanNote(note, "Claim rejected.");
    }

    // The method allows the claimant to withdraw a claim, but only while it is still pending.
    public void cancel() {
        if (status != Status.PENDING) {
            throw new IllegalStateException("Only pending claims can be cancelled.");
        }
        status = Status.CANCELLED;
        decisionNote = "Claim cancelled by claimant.";
    }

    // The helper method returns a default note when the reviewer leaves the note blank.
    private String cleanNote(String note, String defaultNote) {
        return (note == null || note.trim().isEmpty()) ? defaultNote : note.trim();
    }

    // Overridden method: demonstrates runtime polymorphism.
    // The method builds one line that describes every detail of the claim.
    @Override
    public String getRecordDetails() {
        return "Claim " + getClaimId()
                + " | Item " + getItemId()
                + " | Claimant: " + getClaimantName()
                + " | Status: " + status
                + " | Evidence: " + ownershipEvidence
                + " | Decision: " + decisionNote;
    }

    // The method returns the status as text, which is the value that the table in the GUI displays.
    @Override
    public String getStatus() {
        return status.name();
    }

    // Implementation of the Trackable interface.
    // The method gives a shorter summary that is used on the tracking tab.
    @Override
    public String getTrackingDetails() {
        return "Claim " + getClaimId() + " for item " + getItemId()
                + " is " + status + ". " + decisionNote;
    }

    // The toString method reuses the full description so the object prints clearly.
    @Override
    public String toString() {
        return getRecordDetails();
    }
}
