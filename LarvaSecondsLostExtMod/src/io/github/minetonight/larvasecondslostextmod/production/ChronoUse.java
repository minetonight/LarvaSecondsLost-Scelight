package io.github.minetonight.larvasecondslostextmod.production;

/**
 * What a player's chrono-boosted loops did inside a window (epic 23, 3.11 P2): busy on a nexus (workers), busy on an army production
 * structure (producing, warp gate cooldown, transforming), researching, or idle. Chrono efficiency is the busy share.
 */
public final class ChronoUse {

    private final long workers;

    private final long army;

    private final long research;

    private final long idleProduction;

    private final long idleResearch;

    private final long idleOther;

    ChronoUse( final long workers, final long army, final long research, final long idleProduction, final long idleResearch, final long idleOther ) {
        this.workers = workers;
        this.army = army;
        this.research = research;
        this.idleProduction = idleProduction;
        this.idleResearch = idleResearch;
        this.idleOther = idleOther;
    }

    /**
     * @param chrono the player's chrono windows
     * @param production the player's slot timelines (nexuses, gateways, warp gates, robotics facilities, stargates)
     * @param research the player's research intervals
     * @param from first loop of the window
     * @param to loop after the window
     * @return the boosted loops inside the window by what the target did
     */
    public static ChronoUse of( final ChronoWindows chrono, final PlayerProductionAnalysis production, final ResearchIntervals.Result research,
            final int from, final int to ) {
        long workers = 0;
        long army = 0;
        long researching = 0;
        long idleProduction = 0;
        long idleResearch = 0;
        long idleOther = 0;
        for ( final Integer tag : chrono.getTargetTags() ) {
            final StructureTimeline timeline = production.getTimeline( tag.intValue(), ProductionInterval.MAIN_SLOT );
            final boolean researchStructure = research.getStructure( tag.intValue() ) != null;
            for ( final int[] window : chrono.windowsOf( tag.intValue() ) ) {
                final int a = Math.max( from, window[ 0 ] );
                final int b = Math.min( to, window[ 1 ] );
                if ( a >= b )
                    continue;
                final long boosted = b - a;
                if ( timeline != null ) {
                    final long busy = timeline.busyLoopsIn( a, b );
                    if ( timeline.getGroup().isTownhalls() )
                        workers += busy;
                    else
                        army += busy;
                    idleProduction += boosted - busy;
                } else if ( researchStructure ) {
                    final long busy = research.researchingLoopsIn( tag.intValue(), a, b );
                    researching += busy;
                    idleResearch += boosted - busy;
                } else
                    idleOther += boosted;
            }
        }
        return new ChronoUse( workers, army, researching, idleProduction, idleResearch, idleOther );
    }

    /** @return boosted loops on a busy nexus */
    public long getWorkerLoops() {
        return workers;
    }

    /** @return boosted loops on a busy army production structure */
    public long getArmyLoops() {
        return army;
    }

    /** @return boosted loops on a researching structure */
    public long getResearchLoops() {
        return research;
    }

    /** @return boosted loops on an idle target of any kind */
    public long getIdleLoops() {
        return idleProduction + idleResearch + idleOther;
    }

    /** @return every boosted loop */
    public long getBoostedLoops() {
        return workers + army + research + getIdleLoops();
    }

    /** @return busy boosted loops / boosted loops, or null without chrono */
    public Double getEfficiency() {
        return ratio( workers + army + research, getBoostedLoops() );
    }

    /** @return the efficiency without the research structures (their boosted loops left out), or null */
    public Double getEfficiencyWithoutResearch() {
        return ratio( workers + army, workers + army + idleProduction + idleOther );
    }

    private static Double ratio( final long part, final long whole ) {
        return whole <= 0 ? null : Double.valueOf( (double) part / whole );
    }
}
