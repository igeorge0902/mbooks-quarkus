package com.jeet.rest.responserecord.purchase;

import java.util.List;

public record PurchasesResponse(List<PurchaseSummaryItem> purchases) {
}
