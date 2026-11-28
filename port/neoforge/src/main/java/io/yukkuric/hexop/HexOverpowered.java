package io.yukkuric.hexop;

import at.petrak.hexcasting.api.misc.MediaConstants;
import com.mojang.logging.LogUtils;


import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;

public class HexOverpowered {
    public HexOverpowered() {
        INSTANCE = this;
        // common init
        for (String id : new String[]{"hexal","hexparse","mekanism","kubejs"}) if(net.neoforged.fml.ModList.get().isLoaded(id)) LOGGER.warn("HexOverpowered {} adapter retained but not yet qualified for26.3",id);
    }

    public static final String MOD_ID = "hexoverpowered";
    public static HexOverpowered INSTANCE;
    public static final Logger LOGGER = LogUtils.getLogger();

    protected static Identifier ID_NEXUS_INVENTORY = Identifier.parse("hexop:nexus_inv");
    protected static Identifier ID_MEKASUIT_MEDIA_POOL = Identifier.parse("hexop:mekasuit_media");

    public static Identifier opModLoc(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static boolean IsFakePlayer(Player target) {
        // whitelist-ed
        return target.getClass() != ServerPlayer.class;
    }

    public interface DEFAULTS {
        int MANA_MAX = 10 * (int) MediaConstants.CRYSTAL_UNIT;
        int MANA_REGEN = (int) MediaConstants.SHARD_UNIT;
        int MANA_REGEN_INTERVAL = 20;
    }
}
