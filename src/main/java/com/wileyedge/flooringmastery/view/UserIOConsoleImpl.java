package com.wileyedge.flooringmastery.view;

import java.math.BigDecimal;
import java.util.Scanner;

/**
 * Console implementation of UserIO.
 * This class is responsible for all user interaction in the console.
 * It handles displaying messages and safely reading user input.
 * It also includes validation so the program does not crash due to invalid input.
 * This keeps input/output logic separate from business logic (MVC principle).
 */
public class UserIOConsoleImpl implements UserIO {

    private final Scanner scanner = new Scanner(System.in);

    // Prints a message to the console
    @Override
    public void print(String msg) {
        System.out.println(msg);
    }

    // Reads a basic string input from the user
    @Override
    public String readString(String prompt) {
        print(prompt);
        return scanner.nextLine();
    }

    // Reads an integer and keeps asking until valid input is given
    @Override
    public int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readString(prompt));
            } catch (NumberFormatException e) {
                print("Invalid input. Please enter a whole number.");
            }
        }
    }

    // Reads an integer and ensures it is within a valid range
    @Override
    public int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(readString(prompt));

                if (value >= min && value <= max) {
                    return value;
                }

                print("Please enter a number between " + min + " and " + max);
            } catch (NumberFormatException e) {
                print("Invalid input. Please enter a whole number.");
            }
        }
    }

    // Reads a decimal value (used for money, area, etc.)
    @Override
    public BigDecimal readBigDecimal(String prompt) {
        while (true) {
            try {
                return new BigDecimal(readString(prompt));
            } catch (NumberFormatException e) {
                print("Invalid input. Please enter a decimal number.");
            }
        }
    }

    // Reads a decimal value and ensures it is within a valid range
    @Override
    public BigDecimal readBigDecimal(String prompt, BigDecimal min, BigDecimal max) {
        while (true) {
            try {
                BigDecimal value = new BigDecimal(readString(prompt));

                if (value.compareTo(min) >= 0 && value.compareTo(max) <= 0) {
                    return value;
                }

                print("Please enter a value between " + min + " and " + max);
            } catch (NumberFormatException e) {
                print("Invalid input. Please enter a decimal number.");
            }
        }
    }
}