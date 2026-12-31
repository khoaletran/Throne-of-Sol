package sol;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;

/**
 * Optional reflection-based bridge to Xaero's Minimap & World Map synced player tracker.
 * Registers SolParty as a party system (trackingLevel = 2) so party members appear with
 * player head icons on both Xaero's Minimap and World Map at any distance, matching FTB Teams.
 */
final class XaeroCompat {
    private XaeroCompat() {}

    static void register(MinecraftServer server) {
        if (server == null || !ModList.get().isLoaded("xaerominimap")) return;
        try {
            Class<?> dataCls = Class.forName("xaero.common.server.MinecraftServerData");
            Class<?> sysIface = Class.forName("xaero.common.server.radar.tracker.ISyncedPlayerTrackerSystem");
            Method getData = dataCls.getMethod("get", MinecraftServer.class);
            Object data = getData.invoke(null, server);
            if (data == null) return;
            Method getMgr = dataCls.getMethod("getSyncedPlayerTrackerSystemManager");
            Object mgr = getMgr.invoke(data);
            if (mgr == null) return;

            Object tracker = Proxy.newProxyInstance(
                sysIface.getClassLoader(),
                new Class<?>[]{sysIface},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("isPartySystem".equals(name)) return Boolean.TRUE;
                    if ("getTrackingLevel".equals(name) && args != null && args.length >= 2) {
                        if (args[0] instanceof ServerPlayer a && args[1] instanceof ServerPlayer b) {
                            return SolParty.sameParty(a, b) ? 2 : 0;
                        }
                        return 0;
                    }
                    if ("toString".equals(name)) return "SolPartyXaeroTracker";
                    if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                    if ("equals".equals(name)) return proxy == (args != null && args.length > 0 ? args[0] : null);
                    return null;
                }
            );
            Method reg = mgr.getClass().getMethod("register", String.class, sysIface);
            reg.invoke(mgr, "solrpg_party", tracker);
        } catch (Throwable ignored) {}
    }
}
