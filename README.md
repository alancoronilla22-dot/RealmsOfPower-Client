# RealmsOfPower Client Visuals — Minecraft 1.20.1
Source project, not a compiled mod. Java 17, Fabric Loader 0.15.11, Fabric API 0.92.2+1.20.1. No server mod required.

Build in a NEW GitHub repository: extract ZIP, upload contents preserving paths (including hidden .github), commit, open Actions, download successful artifact and extract JAR. Or run Gradle 8.7 `gradle build` locally. Install Fabric for Minecraft 1.20.1 and put Fabric API and the compiled mod JAR in the CLIENT mods directory. Do not put this JAR in Gravel Host plugins. Disable the earlier standalone resource pack if it conflicts. The mod bundles the previous six models; trident held/throwing rendering needs in-game testing.

Server plugin prerequisite: inside createWeapon, after ItemMeta meta = item.getItemMeta(); add:

```java
meta.setCustomModelData(switch (type) {
    case INFERNO -> 7101;
    case FROSTBITE -> 7102;
    case VOID_REAPER -> 7103;
    case STORMBREAKER -> 7104;
    case NATURES_WRATH -> 7105;
    case CELESTIAL -> 7106;
});
```
If already present, do not add again. Rebuild your existing Paper repository (not this repository), stop server, back up and replace only plugin JAR, restart. Reissue weapons to apply model IDs. Keep existing data folder and +20 charge change.

Visual effects respond to exact existing server activation messages while holding a tagged weapon. Normal abilities: 12 local particles over 3 ticks; ultimate: 36 over 6 ticks. No idle loops, extra packets, damage, hitboxes, movement, or cooldown changes. Existing server particles/passives remain unchanged and visible to others. Only your own confirmed activations receive extra rings; not unique animations for every ability, nor custom thrown trident rendering. Vanilla particle settings apply. The message matching is cosmetic and can miss effects if messages are modified or held item changes. No server-side performance improvement is claimed.

Validation: source and JSON packaged; compilation and in-game testing not performed because dependencies are unavailable in the build environment. Test all six models, normal items, ability messages, trident rendering, and FPS before distributing.
