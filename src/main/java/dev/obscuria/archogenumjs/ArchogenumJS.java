package dev.obscuria.archogenumjs;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(ArchogenumJS.MODID)
public class ArchogenumJS {

    public static final String MODID = "archogenumjs";
    private static final Logger LOGGER = LogUtils.getLogger();

    public ArchogenumJS() {
        LOGGER.info("ArchogenumJS mod initialized.");
    }
}
