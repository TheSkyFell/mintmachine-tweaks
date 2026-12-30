package com.mintmachine.tweaks.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GearRulesTest {
    @Test
    void reachGrowsWithTheTierAndStaysInRange() {
        assertEquals(2, GearRules.scytheReach(1));
        assertEquals(8, GearRules.scytheReach(5));
        assertEquals(2, GearRules.scytheReach(0));
        assertEquals(8, GearRules.scytheReach(9));
    }

    @Test
    void wearForCrops() {
        assertEquals(0, GearRules.scytheWear(0));
        assertEquals(1, GearRules.scytheWear(1));
        assertEquals(1, GearRules.scytheWear(4));
        assertEquals(2, GearRules.scytheWear(5));
    }

    @Test
    void halfAsMuchMeatAgain() {
        assertEquals(0, GearRules.extraMeat(0));
        assertEquals(1, GearRules.extraMeat(1));
        assertEquals(1, GearRules.extraMeat(2));
        assertEquals(2, GearRules.extraMeat(3));
    }

    @Test
    void mendsNoMoreThanTheDamage() {
        assertEquals(3, GearRules.mended(3, 10));
        assertEquals(10, GearRules.mended(50, 10));
        assertEquals(0, GearRules.mended(0, 10));
    }

    @Test
    void beamsWaitForMostOfASwing() {
        assertEquals(11, GearRules.beamCooldown(12.5F));
        assertEquals(4, GearRules.beamCooldown(1F));
    }

    @Test
    void knightmetalAxesHitBareTargetsAndTheRestArmoredOnes() {
        assertEquals(2.0F, GearRules.knightlyBonus(false, true));
        assertEquals(0.0F, GearRules.knightlyBonus(false, false));
        assertEquals(2.0F, GearRules.knightlyBonus(true, false));
        assertEquals(0.0F, GearRules.knightlyBonus(true, true));
    }
}
