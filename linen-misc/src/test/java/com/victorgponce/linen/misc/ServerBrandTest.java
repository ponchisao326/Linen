package com.victorgponce.linen.misc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServerBrandTest {

    @Test
    void replacesFabricsDefaultBrandWithLinen() {
        assertEquals("linen", ServerBrand.rebrand("fabric"));
    }

    @Test
    void leavesABrandThatAnotherModAlreadyClaimed() {
        assertEquals("purpur,fabric", ServerBrand.rebrand("purpur,fabric"));
    }
}
