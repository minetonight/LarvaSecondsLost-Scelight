package io.github.minetonight.larvasecondslostextmod;

/**
 * A ranking text, its marked part, its direction and its tooltip (E20-S12; Epic 27, S13): {@code ▲ like Diamond}. The text names the
 * stat's level: the league whose players typically reach the value. The direction compares the value with the players at the player's
 * own level: {@link Direction#UP} (green ▲) when it beats 70 % of them or more, {@link Direction#DOWN} (red ▼) at 30 % or less. Only a
 * ranking with a direction has a marked part, which the painters draw bold in the direction's color; {@code n/a} and a level without a
 * direction have none. Immutable.
 */
final class LarvaRanking {

    /** How the value compares with the players at the player's own level. */
    enum Direction {
        /** Beats 70 % of them or more: green ▲. */
        UP( "\u25B2" ),
        /** Beats 30 % of them or fewer: red ▼. */
        DOWN( "\u25BC" ),
        /** In between, or no level of the player: plain text. */
        NONE( "" );

        /** The mark before the text. */
        final String symbol;

        Direction( final String symbol ) {
            this.symbol = symbol;
        }
    }

    /** No ranking: {@link LarvaStatFormat#NOT_AVAILABLE}, no label. */
    static final LarvaRanking NOT_AVAILABLE = plain( LarvaStatFormat.NOT_AVAILABLE );

    private final String text;

    /** Start of the marked part in {@link #text}, or -1. */
    private final int labelStart;

    /** End (exclusive) of the marked part in {@link #text}, or -1. */
    private final int labelEnd;

    private final Direction direction;

    /** Plain-text tooltip, or null. */
    private final String tooltip;

    private LarvaRanking( final String text, final int labelStart, final int labelEnd, final Direction direction, final String tooltip ) {
        this.text = text;
        this.labelStart = labelStart;
        this.labelEnd = labelEnd;
        this.direction = direction;
        this.tooltip = tooltip;
    }

    /** @return a ranking text without a marked part */
    static LarvaRanking plain( final String text ) {
        if ( text == null )
            throw new IllegalArgumentException( "text is required" );
        return new LarvaRanking( text, -1, -1, Direction.NONE, null );
    }

    /** @return {@code prefix + label + suffix} with the label marked, no direction */
    static LarvaRanking withLabel( final String prefix, final String label, final String suffix ) {
        if ( prefix == null || label == null || label.isEmpty() || suffix == null )
            throw new IllegalArgumentException( "prefix, a non-empty label and suffix are required" );
        return new LarvaRanking( prefix + label + suffix, prefix.length(), prefix.length() + label.length(), Direction.NONE, null );
    }

    /**
     * @param level the level text: {@code like Diamond}
     * @param direction the direction; {@link Direction#NONE} gives a plain text
     * @param tooltip the tooltip, or null
     * @return {@code ▲ like Diamond}, all of it marked, or the plain level without a direction
     */
    static LarvaRanking level( final String level, final Direction direction, final String tooltip ) {
        if ( level == null || level.isEmpty() || direction == null )
            throw new IllegalArgumentException( "a level text and a direction are required" );
        if ( direction == Direction.NONE )
            return new LarvaRanking( level, -1, -1, Direction.NONE, tooltip );
        final String text = direction.symbol + ' ' + level;
        return new LarvaRanking( text, 0, text.length(), direction, tooltip );
    }

    /** @return the same ranking with the text before it, the marked part moved along (the supply rail's {@code rank: }) */
    LarvaRanking prefixed( final String prefix ) {
        return new LarvaRanking( prefix + text, labelStart < 0 ? -1 : prefix.length() + labelStart, labelEnd < 0 ? -1 : prefix.length() + labelEnd,
                direction, tooltip );
    }

    String getText() {
        return text;
    }

    /** @return true if the text has a marked part */
    boolean hasLabel() {
        return labelStart >= 0;
    }

    /** @return start of the marked part, or -1 */
    int getLabelStart() {
        return labelStart;
    }

    /** @return end (exclusive) of the marked part, or -1 */
    int getLabelEnd() {
        return labelEnd;
    }

    Direction getDirection() {
        return direction;
    }

    /** @return the tooltip, or null */
    String getTooltip() {
        return tooltip;
    }

    /** @return the plain-text tooltip as HTML, a sentence per line, or null for null */
    static String tooltipHtml( final String text ) {
        return text == null ? null
                : "<html>" + text.replace( "&", "&amp;" ).replace( "<", "&lt;" ).replace( ">", "&gt;" ).replace( ". ", ".<br/>" ) + "</html>";
    }

    @Override
    public String toString() {
        return text;
    }
}
