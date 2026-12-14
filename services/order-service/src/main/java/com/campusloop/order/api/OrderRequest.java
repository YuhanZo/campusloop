package com.campusloop.order.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * POST /api/orders body (specs/api.md). Field rules mirror the frontend; maximum lengths match the
 * database columns so any valid input can be stored.
 */
public record OrderRequest(
        @NotNull(message = "Customer details are required.") @Valid Customer customer,
        @NotEmpty(message = "The order must contain at least one item.") List<@NotNull(message = "Item is required.") @Valid Line> items,
        @NotNull(message = "Shipping details are required.") @Valid Shipping shipping,
        @NotNull(message = "Payment details are required.") @Valid Payment payment
) {

    public record Customer(
            @NotBlank(message = "Name is required.") @Size(max = 128, message = "Name must be at most 128 characters.") String name,
            @NotBlank(message = "Email is required.") @Email(message = "Enter a valid email address.")
            @Size(max = 255, message = "Email must be at most 255 characters.") String email
    ) {
    }

    public record Line(
            @NotBlank(message = "Item ID is required.") @Size(max = 16, message = "Item ID must be at most 16 characters.")
            @Pattern(regexp = "[A-Za-z0-9-]*", message = "Item ID may contain only letters, digits and hyphens.") String itemId,
            @NotNull(message = "Quantity is required.") @Min(value = 1, message = "Quantity must be at least 1.") Integer quantity
    ) {
    }

    public record Shipping(
            @NotBlank(message = "Recipient name is required.") @Size(max = 128, message = "Recipient name must be at most 128 characters.") String recipientName,
            @NotBlank(message = "Address is required.") @Size(max = 255, message = "Address must be at most 255 characters.") String addressLine1,
            @Size(max = 255, message = "Address line 2 must be at most 255 characters.") String addressLine2,
            @NotBlank(message = "City is required.") @Size(max = 64, message = "City must be at most 64 characters.") String city,
            @NotNull(message = "State is required.") @UsState String state,
            @NotNull(message = "ZIP code is required.")
            @Pattern(regexp = "\\d{5}(-\\d{4})?", message = "Use a 5-digit ZIP or ZIP+4 (12345 or 12345-6789).") String zip
    ) {
    }

    /** Used in memory only: never stored, never logged. */
    public record Payment(
            @NotBlank(message = "Card holder name is required.") @Size(max = 128, message = "Card holder name must be at most 128 characters.") String cardHolderName,
            @NotNull(message = "Card number is required.")
            @Pattern(regexp = "\\d{13,19}", message = "Card number must be 13-19 digits.") String cardNumber,
            @NotNull(message = "Expiration date is required.")
            @Pattern(regexp = "(0[1-9]|1[0-2])/\\d{2}", message = "Use MM/YY.") String expirationDate,
            @NotNull(message = "CVV is required.")
            @Pattern(regexp = "\\d{3,4}", message = "CVV must be 3-4 digits.") String cvv
    ) {
        @Override
        public String toString() {
            return "Payment[redacted]";
        }
    }
}
