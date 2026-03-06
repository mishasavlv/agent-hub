package com.servicewhale.agenthubmiddleware.service;

/**
 * Thrown when attempting to onboard a contractor for milestones they are already onboarded for.
 */
public class OnboardingMilestoneException extends RuntimeException {

    private final String code;

    public OnboardingMilestoneException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}

