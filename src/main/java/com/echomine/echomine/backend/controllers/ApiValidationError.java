package com.echomine.echomine.backend.controllers;

import java.util.Map;

public record ApiValidationError(String message, Map<String, String> fieldErrors) {
}
