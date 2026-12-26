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
        "agent/pzopt-agent.jar", "0B15F5100E3625B0D237359BD7A8010D20D8BA758F2E66D9DFC8A8C6FAC9B346",
        "overrides/zombie/characters/IsoPlayer.class", "8B886A1AAE555D604FC57A54943F5DA4FA78DDB3DCBA40A44CDA2A562ABA9320",
        "overrides/zombie/characters/IsoGameCharacter.class", "CAE4D6FD3985F2FD1548D32A7ECDA22E3539A3C4177DE9FB920DBEDB79AA0E6A",
        "overrides/zombie/iso/IsoMovingObject.class", "2A5DF360D5588FE947CE8D71F3BDA2992B623A17E869EB66A0DEE864E5A56493",
        "overrides/zombie/characters/IsoZombie.class", "18DE4228F524C63C8BD35919A63338151FBD8F59EAE617BF4380765DC1279AFA",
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
            if (!"427c0395-dirty".equals(pzoBuild.getProperty("commit"))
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

