package com.jeet.rest.responserecord.purchase;

public record PurchaseSummaryItem(
        String purchaseId,
        String orderId,
        String movie_name,
        String movie_picture,
        String screeningDate,
        String venue_name,
        String purchaseDate) {
}
