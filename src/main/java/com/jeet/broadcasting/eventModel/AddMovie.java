package com.jeet.broadcasting.eventModel;

import java.io.Serializable;
import java.time.LocalDateTime;

public class AddMovie implements Serializable {
	private static final long serialVersionUID = 1L;

	public String movie;
	public String date;
	public String venue;
	public String screeningId;
	public String screeningDatesId;
	public String eventType;
	/** UTC time the producer created the event (not the screening date). */
	public LocalDateTime createdAt;
}