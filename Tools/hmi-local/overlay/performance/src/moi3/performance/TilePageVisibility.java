package moi3.performance;

import java.util.LinkedHashMap;
import java.util.Map;

/** Settings rows derived from the same page identities used by the factory tile views. */
final class TilePageVisibility {
    static final int HEADING=200;
    /** Groups with several pages open their own list; the others keep one switch in the main list. */
    private static final int GROUP=300,FIRST_GROUP_PAGE=30;
    private static final Map<Integer,NativeTileSpec> ROWS=new LinkedHashMap<>();
    static final String[] TITLES={
        "group.Performance", "page.batteryVoltage", "page.tyrePressures", "page.gearboxOil",
        "page.coolant", "page.oil", null, "page.boost", "page.gMeter", "page.power",
        "page.altitude", "page.steering", "page.compass", "page.hvBattery", "page.electricEnergy",
        "page.yaw", null, null, null, "page.fuelLevel", "page.wheelAngle",
        "page.brakePressure", "page.accelerator", null, null,
        null, null, "page.relativeBoost", null, "page.enginePower",
        "page.absoluteBoost", null, null, "page.realSpeed", "page.torque",
        "page.engineSpeed", "page.shiftLight", "page.shortConsumptionPrimary", "page.shortConsumptionSecondary",
        "page.longConsumptionPrimary", "page.longConsumptionSecondary", "page.analogClock", "page.temperatureSummary", "page.audioVu", "page.audioSpectrum",
        "group.PictureFrame", "group.HmiMonitor", "group.SignalScope", "page.instantConsumption",
        "page.launch100", null, "page.launch60", "page.launch80120", "page.clusterSpeed",
        "page.chargingCurrent", "page.range", "page.engineOilLevel", "page.tyreBattery"
    };

    static {
        for(NativeTileSpec spec:NativeTileSpec.ALL)
            for(int page:spec.visiblePages(0)) ROWS.put(row(spec.kind(page)),spec);
    }

    static String pageTitle(int kind) {
        String key=kind<0||kind>=TITLES.length?null:TITLES[kind];
        return key==null?"":TileText.text("tile."+key);
    }

    private TilePageVisibility(){}
    private static int row(int pageKind){return HEADING+1+pageKind;}
    private static int pageKind(int row){return row-HEADING-1;}
    static boolean owns(int kind){return ROWS.containsKey(kind);}
    static String label(int kind){
        int page=pageKind(kind);
        return pageTitle(page);
    }
    private static boolean grouped(NativeTileSpec spec){return spec.visiblePages(0).length>1;}
    private static int groupIndex(NativeTileSpec spec){return java.util.Arrays.asList(NativeTileSpec.ALL).indexOf(spec);}
    static boolean group(int kind){return kind>=GROUP&&kind<GROUP+NativeTileSpec.ALL.length;}
    static String groupLabel(int kind){return NativeTileSpec.ALL[kind-GROUP].displayTitle();}
    /** Settings page opened by a group row. */
    static int groupPage(int kind){return FIRST_GROUP_PAGE+kind-GROUP;}
    static boolean ownsPage(int page){return group(groupKind(page));}
    static int groupKind(int page){return page-FIRST_GROUP_PAGE+GROUP;}
    /** Settings page that lists this switch, or the main list for a group with one page. */
    static int settingsPage(int kind,int mainPage){
        NativeTileSpec spec=ROWS.get(kind);
        return grouped(spec)?FIRST_GROUP_PAGE+groupIndex(spec):mainPage;
    }
    static boolean checked(int kind){return TileThemeSettings.pageVisible(pageKind(kind));}
    static void toggle(int kind){TileThemeSettings.togglePage(pageKind(kind));}

    static int[] appendRows(int[] settings){
        int[] rows=java.util.Arrays.copyOf(settings,settings.length+1+NativeTileSpec.ALL.length+ROWS.size());
        int index=settings.length;
        rows[index++]=HEADING;
        for(NativeTileSpec spec:NativeTileSpec.ALL){
            if(grouped(spec))rows[index++]=GROUP+groupIndex(spec);
            for(int page:spec.visiblePages(0))rows[index++]=row(spec.kind(page));
        }
        return java.util.Arrays.copyOf(rows,index);
    }
}
