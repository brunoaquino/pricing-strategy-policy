package dev.brunoaquino.pricing.adapter.in.web;

import java.time.Instant;

public record ApiError(Instant timestamp, int status, String error, String message) {
}
