package io.github.minetonight.larvasecondslostextmod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.awt.Font;

import org.junit.Test;

/** Paint code must not derive a new font on every paint: on Java 8 each derive of a composite font leaked its caches until a full GC. */
public class LarvaFontsTest {

    @Test
    public void equalBaseFontsGiveTheSameDerivedInstance() {
        final Font bold = LarvaFonts.bold( new Font( Font.DIALOG, Font.PLAIN, 12 ) );
        assertSame( bold, LarvaFonts.bold( new Font( Font.DIALOG, Font.PLAIN, 12 ) ) );
        assertEquals( Font.BOLD, bold.getStyle() );
        assertEquals( 12, bold.getSize() );
    }

    @Test
    public void aFontAlreadyInTheStyleIsItself() {
        final Font bold = new Font( Font.DIALOG, Font.BOLD, 12 );
        assertSame( bold, LarvaFonts.bold( bold ) );
    }

    @Test
    public void manyDistinctFontsDoNotGrowTheCacheWithoutBound() {
        for ( int size = 1; size <= 200; size++ )
            LarvaFonts.styled( new Font( Font.DIALOG, Font.PLAIN, size ), Font.ITALIC );
        assertTrue( LarvaFonts.size() <= 64 );
    }


    /** The replay page's player names: one bold, 1.25 times larger font per base font, made once. */
    @Test
    public void scaledFontsAreBiggerBoldAndCached() {
        final Font base = new Font( Font.DIALOG, Font.PLAIN, 12 );
        final Font heading = LarvaFonts.scaled( base, Font.BOLD, 1.25f );
        assertEquals( 15.0f, heading.getSize2D(), 0.001f );
        assertTrue( heading.isBold() );
        assertSame( heading, LarvaFonts.scaled( base, Font.BOLD, 1.25f ) );
        assertSame( LarvaFonts.bold( base ), LarvaFonts.bold( base ) );
        assertEquals( 12.0f, LarvaFonts.bold( base ).getSize2D(), 0.001f );
    }
}
