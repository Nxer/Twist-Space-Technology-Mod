package com.Nxer.TwistSpaceTechnology.config.system;

import java.math.BigInteger;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;

public final class SystemConfig extends ConfigSection {

    public final boolean combatStats = bool("activateCombatStats", false, "Enable the unfinished combat stats system.");

    public final SpaceStation spaceStation;
    public final DysonSphere dysonSphere;

    public SystemConfig(ConfigReader reader, ConfigReader dsp) {
        super(reader, "combatstats", "Experimental systems");
        spaceStation = new SpaceStation(reader);
        dysonSphere = new DysonSphere(dsp);
    }

    public static final class SpaceStation extends ConfigSection {

        public final boolean enabled = bool("activateMegaSpaceStation", false, "Enable the mega space station.");

        private SpaceStation(ConfigReader reader) {
            super(reader, "spacestation", "Space station");
        }
    }

    public static final class DysonSphere extends ConfigSection {

        public final boolean enabled = bool("enabled", true, "Enable Dyson Sphere machine crafting | 启用戴森球系统机器合成");

        {
            section("Solar sails and nodes | 太阳帆与节点");
        }

        public final long solarSailPowerPoint = longValue(
            "solarSailPowerPoint",
            524288,
            1,
            Long.MAX_VALUE,
            "Power points per solar sail | 每张太阳帆的产能点数");
        public final long solarSailCanHoldDefault = longValue(
            "solarSailCanHoldDefault",
            2048,
            0,
            Long.MAX_VALUE,
            "Base solar sail capacity | 基础太阳帆容量");
        public final long solarSailCanHoldPerNode = longValue(
            "solarSailCanHoldPerNode",
            256,
            0,
            Long.MAX_VALUE,
            "Solar sail capacity per node | 每个节点增加的太阳帆容量");
        public final BigInteger solarSailPowerPointBig = BigInteger.valueOf(solarSailPowerPoint);

        public long solarSailCapacity(long nodes) {
            if (solarSailCanHoldPerNode > 0
                && nodes > (Long.MAX_VALUE - solarSailCanHoldDefault) / solarSailCanHoldPerNode) return Long.MAX_VALUE;
            return solarSailCanHoldDefault + nodes * solarSailCanHoldPerNode;
        }

        private DysonSphere(ConfigReader reader) {
            super(reader, "dsp", "Dyson Sphere Program | 戴森球计划");
        }
    }
}
