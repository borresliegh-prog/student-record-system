package com.srs.model;

/**
 * Contract for entities capable of producing a formatted text report.
 */
public interface Reportable {
    String generateReport();
}
