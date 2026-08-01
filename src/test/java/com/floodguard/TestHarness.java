package com.floodguard;

import com.floodguard.manager.ThreatLevel;

public final class TestHarness {
    public static void main(String[] args) {
        if (ThreatLevel.valueOf("EMERGENCY") != ThreatLevel.EMERGENCY) {
            throw new AssertionError("Emergency threat level missing");
        }
        System.out.println("Flood Guard unit checks passed");
    }
}
