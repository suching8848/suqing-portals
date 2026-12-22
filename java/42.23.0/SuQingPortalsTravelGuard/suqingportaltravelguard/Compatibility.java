package suqingportaltravelguard;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import me.zed_0xff.zombie_buddy.Exposer;
import zombie.characters.IsoGameCharacter;
import zombie.characters.IsoPlayer;
import zombie.core.Core;
import zombie.iso.IsoMovingObject;

final class Compatibility {
    private static final Map<String, String> STOCK_CLASSES = Map.of(
        "zombie/characters/IsoPlayer.class", "A0EAC6432D3D8A434E27D447F43E4EBF6045E340A0979F379B86D794B6563AC5",
        "zombie/characters/IsoGameCharacter.class", "5D10D108BB5980FE625A5E46E1618C8A662C503800EA887E47D17DE0227D29D6",
        "zombie/characters/PlayerCheats.class", "D9A044754F93D1C298A3C237FA0FF922859E1C209EF5A7737218BB4B764BA421",
        "zombie/iso/IsoMovingObject.class", "5C48B89651BB18AF44C0FFB227776240A88F4652AC6DAFDBD6C4D092C959BF9A"
    );
    private static final Map<String, String> PZO_FILES = Map.of(
        "agent/pzopt-agent.jar", "415435FCC1AC2ADDC7E9F8F87F8333C91D86985A9FDA41A16CF97B7B45C98A15",
        "overrides/zombie/characters/IsoPlayer.class", "EC16F7004B4FE487E3B455EE671B8550433ECC048F41E3191C40275E8D30EA58",
        "overrides/zombie/characters/IsoGameCharacter.class", "9E0E7371D8F8CC843FB3E7C12BAFAC0C0B1AD436E5CDDB99AEDF84A898869BA8",
        "overrides/zombie/iso/IsoMovingObject.class", "FF099B0DE4D52F47C60621023667A4AF62D7B1B95627696739F2A331A962FD67",
        "overrides/zombie/characters/IsoZombie.class", "F14721997694ED3039F0A82009C4AF0EDCC76F8DEAA339510F050EF7F90D5E0E",
        "overrides/zombie/iso/IsoChunkMap.class", "0E8DC67FA5AA358CC6AE59134AC0D951D05DF60B1B5D2AA294A70E885424C38C"
    );
    private static final String ZOMBIE_BUDDY_HASH = "EB79B9876332010733A8E0D7CE4FE0377846059A9E28859029E2A0FB449F6CF2";

    private Compatibility() {}

    private static final class Status {
        private static final boolean VERIFIED = verify();
    }

    static boolean supported() {
        return Status.VERIFIED;
    }

    private static boolean verify() {
        try {
            if (!"42.23.0".equals(Core.getInstance().getVersionNumber())) {
                throw new IOException("unsupported game build");
            }
            Path gameJar = Path.of(Core.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            requireHash(Path.of(Exposer.class.getProtectionDomain().getCodeSource().getLocation().toURI()), ZOMBIE_BUDDY_HASH);
            for (var entry : STOCK_CLASSES.entrySet()) {
                try (InputStream stream = Core.class.getClassLoader().getResourceAsStream(entry.getKey())) {
                    if (stream == null || !entry.getValue().equals(hash(stream))) {
                        throw new IOException("unexpected stock class " + entry.getKey());
                    }
                }
            }
            Path pzo = gameJar.toAbsolutePath().getParent().resolve("pzopt");
            java.util.Properties pzoBuild = new java.util.Properties();
            try (InputStream in = Files.newInputStream(pzo.resolve("build-info.properties"))) {
                pzoBuild.load(in);
            }
            if (!"c6429016-dirty".equals(pzoBuild.getProperty("commit"))
                    || !Core.getGitRevisionString().equals(pzoBuild.getProperty("revision"))) {
                throw new IOException("PZO and the game use different revisions");
            }
            for (var entry : PZO_FILES.entrySet()) {
                requireHash(pzo.resolve(entry.getKey()), entry.getValue());
            }
            // PZO's transformer replaces bytes before class definition, so system
            // resources alone show stock content even with PZO active.
            IsoPlayer.class.getDeclaredField("pzoptLos");
            IsoGameCharacter.class.getDeclaredField("pzoptShadowStamp");
            IsoMovingObject.class.getDeclaredField("pzoptSnapshotIndex");
            return true;
        } catch (Exception | LinkageError error) {
            System.err.println("[SuQingPortalsTravelGuard] Disabled: " + error);
            return false;
        }
    }

    private static void requireHash(Path file, String expected) throws Exception {
        try (InputStream stream = Files.newInputStream(file)) {
            if (!expected.equals(hash(stream))) {
                throw new IOException("unexpected hash for " + file);
            }
        }
    }

    private static String hash(InputStream stream) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] buffer = new byte[65536];
        int count;
        while ((count = stream.read(buffer)) != -1) {
            digest.update(buffer, 0, count);
        }
        return HexFormat.of().withUpperCase().formatHex(digest.digest());
    }
}

