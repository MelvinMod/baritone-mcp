package baritonemcp;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class SettingPolicy {
    private static final Set<String> ALLOWED = new LinkedHashSet<>(List.of("""
            acceptablethrowawayitems
            allowbreak
            allowbreakanyway
            allowdiagonalascend
            allowdiagonaldescend
            allowdownward
            allowinventory
            allowjumpatbuildlimit
            allowonlyexposedores
            allowonlyexposedoresdistance
            allowovershootdiagonaldescend
            allowparkour
            allowparkourascend
            allowparkourplace
            allowplace
            allowplaceinfluidsflow
            allowplaceinfluidssource
            allowsprint
            allowvines
            allowwalkonbottomslab
            allowwalkonmagmablocks
            allowwaterbucketfall
            assumeexternalautotool
            assumesafewalk
            assumestep
            assumewalkonlava
            assumewalkonwater
            autotool
            avoidance
            avoidbreakingmultiplier
            avoidupdatingfallingblocks
            axisheight
            backfill
            blacklistclosestonfailure
            blockbreakspeed
            blockreachdistance
            blockstoavoid
            blockstoavoidbreaking
            blockstodisallowbreaking
            breakfromabove
            buildignoreblocks
            buildignoredirection
            buildignoreexisting
            buildignoreproperties
            buildinlayers
            buildonlyselection
            buildrepeat
            buildrepeatcount
            buildrepeatsneaky
            buildschematicmirror
            buildschematicrotation
            buildskipblocks
            buildsubstitutes
            buildvalidsubstitutes
            cachedchunksexpiryseconds
            cancelongoalinvalidation
            chunkcaching
            disablecompletioncheck
            disconnectonarrival
            dobedwaypoints
            dodeathwaypoints
            elytraallowabovebuildlimit
            elytraallowaboveroof
            elytraallowemergencyland
            elytraallowlandonnetherfortress
            elytraallowtightspaces
            elytraautojump
            elytraautoswap
            elytraconservefireworks
            elytralongdistancethreshold
            elytraminfireworksbeforelanding
            elytraminimumdurability
            elytrapredictterrain
            elytratermsaccepted
            elytrausecache
            enterportal
            explorechunksetminimumsize
            exploreforblocks
            exploremaintainy
            farmmaxscansize
            farmusingselection
            followoffsetdirection
            followoffsetdistance
            followradius
            followtargetmaxdistance
            goalbreakfromabove
            inventorymoveonlyifstationary
            itemsaver
            itemsaverthreshold
            layerheight
            layerorder
            mapartmode
            maxcachedworldscancount
            maxfallheightbucket
            maxfallheightnowater
            maxpathhistorylength
            maxylevelwhilemining
            minegoalupdateinterval
            minemaxorelocationscount
            minescandroppeditems
            minylevelwhilemining
            mobavoidancecoefficient
            mobavoidanceradius
            mobspawneravoidancecoefficient
            mobspawneravoidanceradius
            movementtimeoutticks
            okifair
            okifwater
            overshoottraverse
            pathhistorycutoffamount
            paththroughcachedonly
            pauseminingforfallingblocks
            prefersilktouch
            pruneregionsfromram
            repackonanyblockchange
            replantcrops
            replantnetherwart
            rightclickcontaineronarrival
            rightclickspeed
            schematicfallbackextension
            simplifyunloadedycoord
            skipfailedlayers
            slowpath
            splicepath
            sprintascends
            sprintinwater
            startatlayer
            strictliquidcheck
            ticksbetweeninventorymoves
            useswordtomine
            walkwhilebreaking
            worldexploringchunkoffset
            """.trim().split("\\s+")));

    private static final Set<String> BLOCKED = new LinkedHashSet<>(List.of("""
            render
            color
            freelook
            smoothlook
            legitmine
            anticheat
            chat
            prefix
            toast
            notification
            censor
            echo
            renderselection
            colorselection
            selectionopacity
            selectionlinewidth
            selectioncorners
            opacity
            linewidth
            logger
            notifier
            toaster
            desktop
            randomlooking
            forcelook
            remainwith
            usemessagetag
            fadepath
            pathrender
            goalrender
            blockfreelook
            elytrafreelook
            elytrasmoothlook
            verbosecommandexceptions
            schematicorientation
            """.trim().split("\\s+")));

    private static final List<String> KEY_NAMES = List.of(
            "allowbreak",
            "allowplace",
            "allowsprint",
            "allowparkour",
            "allowparkourplace",
            "allowinventory",
            "autotool",
            "itemsaver",
            "avoidance",
            "maxfallheightnowater",
            "maxfallheightbucket"
    );

    private static final Map<String, String> DESCRIPTIONS = new LinkedHashMap<>();

    static {
        DESCRIPTIONS.put("allowbreak", "Whether Baritone may break blocks while pathing.");
        DESCRIPTIONS.put("allowplace", "Whether Baritone may place blocks while pathing.");
        DESCRIPTIONS.put("allowsprint", "Whether Baritone may sprint.");
        DESCRIPTIONS.put("allowparkour", "Whether Baritone may perform parkour jumps.");
        DESCRIPTIONS.put("allowparkourplace", "Whether Baritone may place blocks to perform parkour.");
        DESCRIPTIONS.put("allowwaterbucketfall", "Whether Baritone may use a water bucket to fall safely.");
        DESCRIPTIONS.put("allowinventory", "Whether Baritone may move items inside the inventory.");
        DESCRIPTIONS.put("avoidance", "Whether Baritone avoids mobs and mob spawners.");
        DESCRIPTIONS.put("mobavoidancecoefficient", "Cost multiplier applied to paths near mobs.");
        DESCRIPTIONS.put("mobavoidanceradius", "Radius in blocks used for mob avoidance.");
        DESCRIPTIONS.put("mobspawneravoidancecoefficient", "Cost multiplier applied to paths near mob spawners.");
        DESCRIPTIONS.put("mobspawneravoidanceradius", "Radius in blocks used for mob spawner avoidance.");
        DESCRIPTIONS.put("autotool", "Whether Baritone automatically selects the best tool.");
        DESCRIPTIONS.put("itemsaver", "Whether Baritone avoids using low-durability items.");
        DESCRIPTIONS.put("itemsaverthreshold", "Durability threshold used by item saver.");
        DESCRIPTIONS.put("maxfallheightnowater", "Maximum fall height allowed without water.");
        DESCRIPTIONS.put("maxfallheightbucket", "Maximum fall height allowed with a water bucket.");
        DESCRIPTIONS.put("allowbreakanyway", "Blocks Baritone may break even when they are normally protected.");
        DESCRIPTIONS.put("blockstoavoidbreaking", "Blocks Baritone should avoid breaking.");
        DESCRIPTIONS.put("blockstodisallowbreaking", "Blocks Baritone must never break.");
        DESCRIPTIONS.put("acceptablethrowawayitems", "Items Baritone may place and discard while pathing or building.");
        DESCRIPTIONS.put("replantcrops", "Whether Baritone replants crops after harvesting.");
        DESCRIPTIONS.put("replantnetherwart", "Whether Baritone replants nether wart after harvesting.");
        DESCRIPTIONS.put("buildinlayers", "Whether the builder works in layers.");
        DESCRIPTIONS.put("exploreforblocks", "Whether mining explores for target blocks.");
        DESCRIPTIONS.put("allowonlyexposedores", "Whether mining only targets exposed ores.");
        DESCRIPTIONS.put("followradius", "Radius used by the follow command.");
        DESCRIPTIONS.put("elytrausecache", "Whether elytra pathing uses the terrain cache.");
        DESCRIPTIONS.put("elytratermsaccepted", "Must be true before elytra pathing is allowed.");
        DESCRIPTIONS.put("paththroughcachedonly", "Whether pathing is restricted to cached chunks.");
        DESCRIPTIONS.put("buildignoreexisting", "Whether the builder ignores blocks that already match the schematic.");
        DESCRIPTIONS.put("buildonlyselection", "Whether the builder only builds inside the current selection.");
        DESCRIPTIONS.put("mapartmode", "Whether map art mode is enabled.");
        DESCRIPTIONS.put("disablecompletioncheck", "Whether the builder skips its completion check.");
    }

    private SettingPolicy() {
    }

    public static boolean isAllowed(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        String normalized = name.toLowerCase(Locale.ROOT);
        if (!ALLOWED.contains(normalized)) {
            return false;
        }
        for (String fragment : BLOCKED) {
            if (normalized.contains(fragment)) {
                return false;
            }
        }
        return true;
    }

    public static Set<String> allowedNames() {
        return ALLOWED;
    }

    public static List<String> keyNames() {
        return KEY_NAMES;
    }

    public static String description(String name) {
        if (name == null) {
            return null;
        }
        return DESCRIPTIONS.get(name.toLowerCase(Locale.ROOT));
    }
}
