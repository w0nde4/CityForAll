package com.example.accessmap.common.geo;

import com.example.accessmap.common.exception.BusinessValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BboxTest {

    private static final double EPS = 1e-9;

    @Test
    void parsesValidBbox() {
        Bbox bbox = Bbox.parse("50.1,53.1,50.3,53.3");

        assertEquals(50.1, bbox.minLon(), EPS);
        assertEquals(53.1, bbox.minLat(), EPS);
        assertEquals(50.3, bbox.maxLon(), EPS);
        assertEquals(53.3, bbox.maxLat(), EPS);
    }

    @Test
    void emptyValueMeansNoFilter() {
        assertNull(Bbox.parse(null));
        assertNull(Bbox.parse("  "));
    }

    @Test
    void rejectsWrongNumberOfParts() {
        BusinessValidationException ex =
                assertThrows(BusinessValidationException.class, () -> Bbox.parse("50.1,53.1,50.3"));
        assertEquals("bbox", ex.getFieldErrors().keySet().iterator().next());
    }

    @Test
    void rejectsInvertedBbox() {
        assertThrows(BusinessValidationException.class, () -> Bbox.parse("50.3,53.3,50.1,53.1"));
    }

    @Test
    void rejectsNonNumericValues() {
        assertThrows(BusinessValidationException.class, () -> Bbox.parse("a,b,c,d"));
    }
}
