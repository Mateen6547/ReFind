/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package claimsrecovery;

/**
 *
 * @author mateen
 * Defines a common tracking operation for records that can be followed.
 * Claim and Recovery both implement this interface, so the controller can
 * handle them in the same way.
 */
public interface Trackable {
    // The method returns a short description of the record's current position.
    String getTrackingDetails();
}
