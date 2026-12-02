package org.wheeloffortune.backend.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
public class Player {

    @Setter
    private Long id;

    @Setter
    private String firstName;

    @Setter
    private String lastName;

    private int roundEarnings;
    private int totalEarnings;

    public Player(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public void updateRoundEarnings(int amount) {
        roundEarnings += amount;
    }

    public void resetRoundEarnings() {
        roundEarnings = 0;
    }

    public void bankRoundEarnings() {
        totalEarnings += roundEarnings;
        roundEarnings = 0;
    }

    public String getFullName() {
        String first = firstName == null ? "" : firstName.trim();
        String last = lastName == null ? "" : lastName.trim();
        return (first + " " + last).trim();
    }
}