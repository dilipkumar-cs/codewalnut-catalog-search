package com.codewalnut.catalog.exception;

/** One invalid request field, as listed in the {@code errors} array of a 400 response. */
public record ApiFieldError(String field, String message) {
}
