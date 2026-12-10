# Resolve Mod — Design Notes

**Document status:** Updated working specification (revision 4)  
**Last updated:** 2026-12-09  
**Target platform:** Minecraft 1.20.1 Forge  
**Project type:** Standalone mod, single-player

## Status key

- **Agreed** — the core mechanic, name, or direction has been accepted.
- **Working proposal** — a suggested rule or number that has not been confirmed. Accept it or change it.
- **Open** — a decision is still needed.
- **Existing prototype** — retain the current prototype as the source of truth; do not replace it with a new design proposal.

This document records the current design discussion. Exact values such as damage, duration, costs, cooldowns, ranges, and progression thresholds should be treated as provisional unless explicitly marked otherwise.

## Revision notes (what changed in revision 4)

- **Agreed:** The name **Eidolon** is kept, even though another Forge mod uses it. This mod uses its own unique mod id (section 0).
- **Agreed:** Bound undead are stored as saved data on the player. Purgatory stays as a place to visit, not where undead actually live (section 5.4).
- **Agreed:** No extra death penalty. The death rules in section 10 stay as they are.
- **Open (noted):** Burden growth over a long game and easy release of undead (section 12).
- **Open (noted):** Damage testing for Impact plus the offense pool, and whether Impact multiplies enchantment damage (section 12). Balancing comes later.

## Revision notes (what changed in revision 3)

- **Agreed:** Anima is renamed **Vigor**.
- **Agreed:** The mod is single-player only.
- **Agreed:** Death rules added (new section 10).
- **Agreed:** Conduit and Ascendancy are the datapack's Monarch's Aura and Dark Mantle. Their real rules are now written in section 7.
- **Working proposal:** Impact now costs Resolve per enhanced attack (section 3.1).
- **Working proposal:** Stacking caps now cover offense, and mod bonuses use attribute modifiers instead of potion effects (section 9).
- **Working proposal:** Rot is split internally into Burden and Stain, and the ownership question is settled with a deployed-undead cap (section 6).
- **Working proposal:** Eidolon rules added for death, travel, Resolve lock, and emotion progression (section 4.1 and 4.6).
- **Working proposal:** Starting numbers for Resolve, Vigor, and Impact added (section 1.1).

---

## 0. Project foundations

- **Agreed:** The mod is standalone, not an addon.
- **Agreed:** The mod is single-player only. There is no multiplayer support or testing. Game logic should still follow the normal Forge server/client split, because single-player runs an internal server anyway.
- **Agreed:** The mod is named **Resolve**, after its main resource.
- **Agreed:** The companion keeps the name **Eidolon**. Another Forge mod already uses that name, so this mod must use its own unique mod id and package, and must not depend on or conflict with that mod.
- **Agreed:** The power system is inspired by Project Moon, without directly copying its systems or terminology.
- **Agreed:** Target Minecraft version is **1.20.1 Forge**.
- **Working plan:** Build around a shared core system first: player data, Resolve, HUD, keybinds, saving, and death handling. Individual powers plug into that foundation.
- **Working plan:** Reimplement the relevant Shadow Monarch datapack mechanics in Java rather than requiring the Origins mod. The datapack is a design reference for the necromancy system, not a requirement that the finished mod depend on it.

## 1. Resolve — main resource

**Agreed core rules**

- Resolve is the mod's mana-like resource. Powers spend it to activate, maintain, or use abilities.
- Starting maximum: **100 Resolve**.
- Hard maximum: **1000 Resolve**, intended to be reached only in the endgame.
- Maximum Resolve increases as the player spends Resolve. Progress should be based on the amount spent, not simply the number of times an ability is activated; this prevents cheap abilities from being an efficient growth exploit.
- Resolve growth counts fully during combat and is reduced outside combat to discourage idle farming.
- Resolve regenerates passively. Regeneration is faster during combat, with a small additional bonus at low health.
- Maximum Resolve and current Resolve are both kept when the player dies (see section 10).

**Open / balance work**

- Exact growth formula and the reduced out-of-combat growth rate.
- Whether diminishing returns should further slow maximum-Resolve growth at higher values.
- Exact passive, combat, and low-health regeneration rates.
- The precise rules that define when the player is considered in combat.

### 1.1 Starting numbers (working proposal, new)

These are test values only. They should all live in one config file so they can be changed without rebuilding the mod. Rates are percent of the player's **current maximum** Resolve per second.

| Setting | Starting value |
|---|---|
| Starting maximum | 100 |
| Hard maximum | 1000 |
| Passive regeneration | 1% of max per second, always on |
| Combat regeneration | 3% of max per second (replaces passive, does not add to it) |
| Low-health bonus | +0.5% of max per second while health is 30% or lower |
| "In combat" | Starts when the player deals or takes damage with a hostile; ends 10 seconds after the last hit |
| Maximum growth | +1 max for every **0.5 × current max** Resolve spent (50 at 100 max, 250 at 500, 500 at 1000) |
| Growth outside combat | 10% of normal |
| Vigor | Can turn on at 35% Resolve or more; shuts off below 35%; drains 1% of max per second; gives +15% damage reduction and +10% movement speed |
| Impact cost | 0.5% of max per active ring per enhanced attack |
| Ring and Vigor flicker guard | A ring band is lost at its threshold and comes back only 5 points above it (for example, lost below 75%, back at 80%) |

**Why these numbers**

- Passive 1% and combat 3% match the earlier 1 and 3 per second at the starting 100 max.
- Vigor and Impact use percent of max, so they scale on their own as the pool grows. Eidolon, undead, and domain costs will use flat numbers, so a bigger pool lets the player afford more of them. That is why growth matters.
- Because regeneration and growth cost both scale with max, growth happens at a steady pace. A rough check gave about **18 hours of play** to reach 1000 (30% of the time in combat, 70% of regeneration spent). The range is about 10 hours for heavy fighters and 35 or more for light fighters. Change the 0.5 factor to change the pace.
- A rough fight check (1.6 attacks per second): 5 rings last only about 5 seconds. With Vigor on, the player settles at about 2 rings. Without Vigor, the player can hold about 4 rings near the 75% line. This needs real testing.
- The flicker guard is needed because costs push Resolve to the edge of a band, which would otherwise switch rings on and off every second.

Rupture, Quake, Eidolon, undead, and domain costs are not set yet. They come when those steps are reached.

## 2. Vigor — personal enhancement

*Former working names: Shin, then Anima. Renamed because "Anima" (soul) was confusing next to the necromancy souls.*

**Agreed identity:** Vigor is personal power. It affects the player only and does not draw power from summons, companions, or the dead.

**Working mechanics**

- Toggleable enhancement.
- Provides defense and a small movement-speed increase.
- Intended to be one of the least expensive sustained powers.
- Its Resolve drain counts as spending for maximum-Resolve growth.

**Open / balance work**

- Exact defensive and movement bonuses.
- Resolve drain and whether it remains close to passive regeneration.
- Minimum Resolve requirement or any automatic shutoff threshold.

## 3. Impact — attack enhancement

*Former working name: Mang.*

**Agreed identity:** Impact enhances an intentional attack. It is not an autonomous targeting or mob-manipulation system. The player's attack, aim, collision, or chosen action determines what is hit; Impact does not independently seek or home in on targets.

### 3.1 Rings, activation, and cost

- Maximum of **five Impact rings**.
- Rings are built up through combat and are retained when the player is hit; taking a hit may drain Resolve instead of removing rings.
- Built-up rings and active rings are distinct. Resolve percentage determines how many of the player's rings can currently provide their benefits.
- If Resolve drops below a threshold, the corresponding ring benefits become inactive; the rings are not erased. Benefits reactivate automatically when Resolve is restored.
- Impact that has been placed on something (an imbued item, projectile, or other applied object) disappears when the player dies. Earned rings, training, and mastery stages are kept (see section 10).

**Working proposal (new): Resolve cost per attack**

- Each Impact-enhanced attack spends Resolve.
- Starting test value: **0.5% of current maximum Resolve per active ring**. Five active rings would cost 2.5% of maximum per attack.
- The cost scales with maximum Resolve so it does not become trivial late in the game.
- Inactive rings (below their threshold) cost nothing.
- This spending counts toward maximum-Resolve growth.
- Reason: without a cost, a player at 95% Resolve would have a free ×4 damage multiplier on every hit, and a melee-only player would never grow their maximum Resolve.
- Rupture and Quake have their own, larger costs (open).

**Working threshold bands**

| Resolve percentage | Impact benefits available |
|---|---|
| Below 50% | No active ring benefits |
| 50%–below 75% | 1–2 active rings, subject to rings built up |
| 75%–below 95% | 3–4 active rings, subject to rings built up |
| 95% or higher | Up to 5 active rings, subject to rings built up |

The previously discussed Vigor threshold of 35% is a working reference, not a finalized requirement. Exact thresholds and ring-building rules remain subject to balancing.

**Candidate damage multipliers from the earlier design discussion**

| Ring count | Candidate multiplier |
|---|---:|
| 1 | 1.3× |
| 2 | 1.7× |
| 3 | 2.2× |
| 4 | 3× |
| 5 | 4× |

These are candidate fixed multipliers, not an exact formula, and not yet final balance values. They roughly grow by about 1.3× per ring.

### 3.2 Impact mastery stages

The four mastery stages and names are agreed:

1. **Infusion** — apply Impact to fists and melee weapons.
2. **Imbuement** — apply Impact to other objects and attacks, such as tools, arrows, and thrown attacks.
3. **Projection** — project Impact beyond the body, such as an air punch that releases a shockwave.
4. **Manifestation** — apply Impact to the surrounding environment, such as the ground.

Mastery is trained through real combat. If the player attempts an application beyond their current mastery, it simply does not work.

**Version 1 scope**

- Block manipulation/projectile attacks are excluded from the initial release and may be considered for a future update.
- Mob manipulation is not an independent ability. Impact only enhances an intentional attack; it does not autonomously grab, target, or move mobs.

### 3.3 Named Impact abilities

**Rupture**

- An air punch that releases a concentrated shockwave.
- It is an application of Projection and follows the intentional-attack rule.
- Exact range, target handling, damage, Resolve cost, and obstruction behavior remain open.

**Quake**

- The player wraps a fist or foot in Impact and punches or stomps the ground.
- Impact travels through the ground as a circular shockwave, damaging and knocking back enemies.
- Exact radius, damage, cost, cooldown, and terrain interaction remain open. Terrain destruction should not be assumed without a separate decision.

**Open / balance work**

- Ring acquisition conditions and exact training requirements for each mastery stage.
- Final Resolve thresholds, per-attack cost, and multipliers.
- Rupture and Quake numerical values and detailed behavior.

## 4. Eidolon — emotion companion

**Agreed identity and structure**

- There is one unique companion called the **Eidolon**. It changes form and abilities according to the player's active emotion; it is not four independent summons.
- Only **one Eidolon** can be active at a time.
- Each emotion has its own progression: **I, II, III, IV, V, EX**.
- The active Eidolon form corresponds to the currently selected emotion.
- Having the Eidolon summoned locks a portion of the player's maximum Resolve. Exact lock percentages are not yet finalized.
- The Eidolon is a companion that complements the player's combat rather than replacing the player as the primary combatant.

### 4.1 Emotion selection and progression

The agreed interaction concept is a radial selection menu:

- Hold the emotion key to display a four-section radial menu.
- Move the mouse toward an emotion and release the key to confirm.
- Escape cancels the selection.
- Locked emotions appear dimmed.
- If the Eidolon is already active, selecting another emotion changes its form. If no Eidolon is active, the selected emotion determines its form when next summoned.

A precise switching cooldown has not been finalized.

**Emotion progression (restored from the earlier agreement)**

Emotions are progressed through gameplay rather than simply granted from a menu. The radial menu selects among emotions the player has access to; it does not replace their progression requirements. Each emotion has its own progress that fills from these triggers:

| Emotion | Progress comes from |
|---|---|
| **Grief** | Taking damage and surviving; losing a pet |
| **Fear** | Nearly dying; being in darkness; retreating from a fight |
| **Calm** | Patience: mining, building, and long fights without being hit |
| **Rage** | Kills, winning clashes, and chain fights |

- **Agreed:** Each emotion levels separately.
- **Working proposal:** Only real hostile combat counts for Grief, Fear, and Rage triggers. Hits on invulnerable targets or non-hostile objects do not count.
- **Open:** Progress amounts needed for each rank, and which actions count how much.

### 4.2 Grief — Giant Tortoise

**Role:** Tank and protection.

**Passive — Shared Burden**

- Transfers a portion of the player's incoming damage to the Giant Tortoise, which has its own health pool.
- Protects the player only; it does not transfer damage away from nearby allies.
- There is no distance requirement between the player and the active Giant Tortoise for Shared Burden to function.
- The transfer percentage and detailed damage calculation are not finalized.
- Shared Burden works only while the Giant Tortoise is active. If it is down or unsummoned, no damage is transferred (see section 4.6).

**Active — Hearthshell**

- The Giant Tortoise creates a protective area around itself, protecting the player and nearby allies.
- The protection uses a combined system:
  1. A barrier with its own health pool absorbs incoming damage first.
  2. Damage that exceeds the barrier's remaining health is reduced before reaching the protected entity.
  3. Once the barrier is depleted, the damage-reduction effect remains until Hearthshell's duration expires.
- Exact barrier health, damage reduction, area, duration, and cooldown remain open.

**EX ultimate — World's Shelter**

- The Giant Tortoise withdraws into its shell and creates a large, stationary sanctuary.
- The sanctuary has a stronger and larger protective barrier than Hearthshell.
- Damage reduction continues after the barrier is depleted, until the ultimate ends.
- The Tortoise cannot move while maintaining World's Shelter.
- It does not grant complete invulnerability.
- Exact duration, barrier health, damage reduction, area, Resolve cost, and cooldown remain open.

**Progression outline**

- Ranks I–II improve Shared Burden.
- Rank III unlocks Hearthshell.
- Ranks IV–V improve Shared Burden and Hearthshell.
- EX unlocks World's Shelter.
- Exact rank-by-rank scaling remains open.

### 4.3 Fear — Black Shuck

**Role:** Scout, tracker, and ambusher.

**Passive — Dread Scent**

- Rank I: Detects nearby hostile creatures and gives directional information about their locations.
- Rank II: Increases detection range and allows tracking of trails from recently encountered enemies.
- Rank III: Distinguishes especially dangerous hostile creatures from ordinary threats.
- Rank IV: Detects enemies attempting to hide or approach stealthily.
- Rank V: Tracks selected targets over greater distances, including after they leave the immediate area.
- EX: Greatly enhances Dread Scent while Wild Hunt is active.

**Active — Black Pursuit**

- Unlocks at Rank III.
- The player selects a hostile target; the Black Shuck rushes toward it, attacks, and applies a temporary mark.
- Rank IV improves the mark by slowing the target and making it easier to track.
- Rank V further weakens the marked target, allowing the owner's attacks to deal additional damage against it.
- The Shuck returns to companion behavior after its pursuit rather than replacing the player's combat.

**EX ultimate — Wild Hunt**

- Marks multiple hostile targets in a large area.
- The Black Shuck rapidly pursues marked targets and attacks them in succession.
- Marked enemies become more vulnerable to the owner's attacks.
- The owner receives enhanced tracking information for hunted targets.
- Duration, area, Resolve cost, damage, and cooldown remain open.

### 4.4 Calm — Qilin

**Role:** Support, healing, and cleansing.

**Passive — Serenity**

- Rank I: Slowly restores a small amount of the owner's health.
- Rank II: Improves passive healing.
- Rank III: Makes passive healing more effective during combat.
- Rank IV: Extends a weaker version of the effect to nearby allies.
- Rank V: Further improves healing and reduces the duration of selected negative status effects affecting the owner and nearby allies.

**Active — Merciful Current**

- Unlocks at Rank III.
- Releases an area-of-effect restorative pulse that heals the player and nearby allies.
- Rank III removes one selected negative status effect.
- Rank IV improves healing and allows additional negative effects to be removed.
- Rank V further improves healing and grants a temporary recovery effect.
- The effect does not require individually selecting each ally.

**EX ultimate — Stillwater Sanctuary**

- Creates a restorative field that moves with the Qilin.
- Continuously restores health to the player and nearby allies.
- Periodically cleanses selected negative status effects.
- Grants increased resistance to incoming damage.
- Strengthens Serenity and Merciful Current while active.
- It cannot resurrect fallen players or instantly restore everyone to full health.
- Duration, area, healing, Resolve cost, and cooldown remain open.

### 4.5 Rage — Phoenix

**Role:** Offense, aggression, and burst damage.

**Passive — Fury**

- Successful attacks by the player against hostile creatures build Fury, increasing the Phoenix's offensive power.
- Rank I: Unlocks Fury accumulation.
- Rank II: Fury builds faster and takes longer to decay when combat pauses.
- Rank III: Fury also increases Cinder Dive's damage.
- Rank IV: At higher Fury, the Phoenix attacks faster and its attacks become more likely to ignite enemies.
- Rank V: At maximum Fury, the player's attacks receive a temporary offensive enhancement.
- Fury should reward real combat rather than repeated hits against invulnerable targets or non-hostile objects.

**Active — Cinder Dive**

- Unlocks at Rank III.
- The Phoenix flies up and dives toward a selected hostile target.
- The impact deals concentrated fire damage to the primary target, damages nearby enemies, and briefly ignites affected enemies.
- Rank IV increases the explosion radius and strengthens the burning effect.
- Rank V adds a secondary wave of flames that damages nearby enemies and extends burning.
- Damage scales with the player's accumulated Fury.

**EX ultimate — Rising Inferno**

- The Phoenix ascends before descending in a powerful fiery strike over a large area.
- The initial impact creates a large explosion, followed by a temporary field of flames.
- Enemies affected become more vulnerable to the owner's attacks for a limited time.
- The owner receives a temporary offensive enhancement.
- Fury is fully restored upon activation.
- The Phoenix cannot repeatedly use Cinder Dive during the ultimate.
- It must not destroy blocks or permanently ignite the surrounding environment.
- Duration, area, damage, Resolve cost, and cooldown remain open.

### 4.6 Eidolon survival and edge cases (new)

- **Agreed:** If the player dies, the Eidolon despawns. The player can simply summon it again as usual.
- **Working proposal:** The Eidolon has its own health. If it is defeated, it is forced to unsummon, the Resolve lock is released while it is down, and re-summoning is blocked for a cooldown (length open).
- **Working proposal:** The Eidolon travels with the player. If the player changes dimension, or is far away, the Eidolon is teleported to the player. This keeps Shared Burden's "no distance requirement" safe.
- **Working proposal:** Shared Burden, Hearthshell, and all other Eidolon effects do nothing while the Eidolon is down or unsummoned.
- **Working proposal:** "Full Resolve" for Inner World means full of the player's currently available maximum, which is the maximum minus any portion locked by the Eidolon.
- **Open:** Eidolon health pool, cooldown length, and whether the Resolve lock scales with emotion rank.

## 5. Necromancy

The necromancy system is based on the old Shadow Monarch datapack, but its terminology and implementation are being adapted for this standalone mod.

### 5.1 Agreed terminology

| Function | Current name | Meaning |
|---|---|---|
| Obtain souls from defeated mobs | **Harvest** | Acquire a soul after defeating a creature. |
| Attempt to raise a soul | **Call** | Attempt to turn a harvested soul into an undead. |
| Command an existing undead | **Serve** | Give an order or command to an already-raised undead. |
| Bind and keep an undead | **Oath** | Establish the player's bond with an undead. |
| Undead storage dimension | **Purgatory** | Place where bound undead are kept. Their data is saved on the player; the dimension is a visitable space. |
| Exchange positions with an undead | **Swap** | Switch the player's position with a targeted undead. |
| Take control of nearby undead | **Override** | Temporarily take control of nearby undead. |
| Necromancy domain | **Graveyard** | Domain that empowers the player's deployed undead. |

**Important distinction:** Call is the attempt to raise a soul. Oath is the act of binding/keeping the raised undead. Serve is a command given to an undead that already exists. These are separate functions.

### 5.2 Undead ranks

The seven agreed ranks, from lowest to highest, are:

1. **Thrall**
2. **Husk**
3. **Wight**
4. **Wraith**
5. **Revenant**
6. **Abomination**
7. **Calamity**

These names replace the old datapack rank names (Normal, Elite, Knight, Elite Knight, General, Marshal, Grand Marshal, in that order).

### 5.3 Souls, Call, and undead behavior

- The retained datapack concept is that a defeated mob can yield a soul, with rank based on the mob's maximum health.
- Call attempts to raise a harvested soul. The reference design uses up to three attempts per soul, with higher-rank souls being harder to raise.
- The exact health thresholds for ranks and Call success probabilities must be recalibrated for the mod.
- Bound undead retain their rank and are intended to be meaningful, powerful companions rather than disposable units.
- Undead may have endless regeneration. When an eligible undead is revived after being destroyed, the revival costs Resolve and adds Rot.
- Smite weapons are retained as a special weakness: they can severely damage undead and may permanently destroy them. Exact rules need implementation testing.

### 5.4 Oath, Serve, and Purgatory

- Oath binds/keeps a raised undead as part of the player's collection.
- Serve issues commands to an already-raised undead; it is not the raising mechanic.
- Purgatory stores bound undead.
- **Agreed (revision 4):** Stored undead are kept as saved data on the player (their rank, health, and other needed data), not as live entities inside a dimension. This avoids bugs from entities in unloaded dimensions. Purgatory itself is a place the player can visit, and the altar lives there. It does not hold the undead data.
- **Agreed correction:** Purgatory can be entered even when it contains no undead. It is an initially empty dimension; entry does not require at least one stored undead.
- Stored undead do not continuously drain Resolve. Resolve is spent when bringing them out/deploying them.
- Summoning can be organized by rank or by summoning all eligible stored undead, subject to the deployment limit below.
- **Working proposal (new):** There is a cap on how many undead can be deployed in the world at once. Starting test value: **20**, to be tuned for game performance. Stored undead are not limited by this cap.
- **Working proposal (new):** The player can release an undead (break its Oath). This removes its Burden (see section 6).

### 5.5 Swap and Override

- **Swap:** Switch places with an undead selected by the player.
- **Override:** Take control of nearby undead for a limited period.
- Their exact targeting, range, prerequisites, duration, and restrictions remain open. Any prior datapack prerequisite should not be assumed until explicitly confirmed for this version.
- For reference, the datapack's Undead Rule is unlocked by killing the Wither, lasts about 5 minutes per use, and has a 10-minute cooldown.

### 5.6 Features excluded from the initial release

The following datapack features are cut from the current Version 1 scope:

- Daily Quest
- Shadow Guard
- Shadow Mounts

## 6. Rot — necromantic corruption and burden

**Agreed identity:** Rot is a single overarching corruption/burden system associated with maintaining and reviving undead. It is not another Resolve bar, and it does not reduce the player's maximum Resolve. The player sees one Rot value.

### 6.1 Sources of Rot

**Binding burden**

- Bound undead contribute to the player's Rot burden.
- Stronger/higher-ranked undead should generally contribute more burden than weaker undead.
- The burden remains relevant even while an undead is stored in Purgatory; storing it does not erase the cost of keeping it bound.

**Revival strain**

- Reviving an undead with endless regeneration costs Resolve and adds Rot.
- Higher-ranked undead may add more Rot per revival.
- Repeated revivals continue to add Rot.

**Working proposal (new): internal split into Burden and Stain**

- Internally, total Rot = **Burden** + **Stain**.
- **Burden** comes from bound undead. It stays for as long as they are bound and cannot be cleansed. It only goes down if an undead is released.
- **Stain** comes from revivals. It can be cleansed at the Purgatory altar (section 6.3).
- The player still sees only one number called Rot. All consequences use the total.
- Reason: without this split, an altar could not remove Rot that comes from binding.

### 6.2 Consequences of Rot

- Rot creates progressively stronger limitations on necromancy as it accumulates.
- Working examples include increased Resolve costs for necromancy abilities and reduced reliability when using Call, particularly on higher-ranked souls.
- Rot does **not** reduce maximum Resolve.
- Rot should be manageable and consequential without making ordinary necromancy use feel arbitrarily punishing.
- Rot is not generated merely by activating Graveyard. Conduit/Ascendancy and other possible Rot sources should not be added without a separate decision.

### 6.3 Cleansing Rot

- The accepted direction is to make Purgatory the primary location for Rot cleansing.
- A dedicated altar or ritual can remove some accumulated Rot. Under the proposal above, it removes Stain only.
- Cleansing should require a deliberate activity and specific materials rather than erasing all Rot instantly.
- Exact ingredients, costs, ritual duration, and amount removed remain open.

### 6.4 Limits on undead (settled as a working proposal)

- **Working proposal:** There is **no hard cap on how many undead the player owns.** Rot is the soft limit: more bound undead means more Burden, which makes Call less reliable and necromancy costlier. This creates its own feedback loop (bind strong undead, then it gets harder to raise more).
- **Working proposal:** There **is** a hard cap on deployed undead, for game performance (section 5.4).
- **Working proposal:** Rot stays when the player dies (section 10).

## 7. Conduit and Ascendancy — borrowed power

*Former working names: Aura and Dark Mantle (Monarch's Aura and Monarch's Dark Mantle in the datapack).*

- **Agreed names:** Conduit is the first tier of borrowed power; Ascendancy is the advanced tier.
- The concept is borrowed power from the player's strongest eligible allies. **Agreed:** it works with both undead and the Eidolon.
- Conduit and Ascendancy are mutually exclusive; Ascendancy replaces Conduit rather than stacking on top of it.
- These systems can coexist with Vigor and Inner World under the agreed stacking policy.

**Existing prototype:** The datapack's Monarch's Aura and Dark Mantle are the prototype and remain the source of truth for the rules below.

### 7.1 Datapack rules (source of truth)

**Rank mapping (by position in the rank order)**

| Datapack rank | Mod rank |
|---|---|
| Normal | Thrall |
| Elite | Husk |
| Knight | Wight |
| Elite Knight | Wraith |
| General | Revenant |
| Marshal | Abomination |
| Grand Marshal | Calamity |

**Conduit (Monarch's Aura)**

- Toggle. Borrows the power of your stronger shadows, shown by a purple glow.
- Requires **one** of these stored: 5 Wraiths, or 3 Revenants, or 2 Abominations, or 1 Calamity.
- Gives: Strength, Speed II, Jump Boost II, Resistance II, Haste, Regeneration.
- Drains hunger over time in the datapack.

**Ascendancy (Monarch's Dark Mantle)**

- Entered from Conduit: toggled with sneak + the same key while Conduit is active. Pressing the key without sneaking turns it off.
- Requires: 1 Calamity, **or** 2 Abominations, **or** (5 Wraiths **and** 3 Revenants).
- Gives: Strength II, Speed IV, Jump Boost IV, Resistance IV, Haste II, Regeneration II.
- Shown by a purple glow and dark black skin.
- Drains hunger over time in the datapack.

In the datapack, shadows stored in the storage dimension count toward the requirement.

### 7.2 Changes for this mod (working proposals)

- **Resource:** hunger drain is replaced by a Resolve drain while active. Ascendancy drains more than Conduit. Both should cost more than Vigor. Exact values open.
- **Bound undead count** toward the requirement whether they are stored in Purgatory or deployed.
- **The Eidolon counts as one ally** of a tier set by its current emotion rank, so summons work too: I–II as a Wight, III–IV as a Wraith, V as a Revenant, EX as an Abomination. Undead and the Eidolon count together (for example, 2 Revenants plus an Eidolon at rank V meets "3 Revenants" for Conduit). Exact tiers are open.
- **Caps:** the datapack uses vanilla potion effects. If those numbers are effect levels, Resistance IV alone is about 80% damage reduction and Speed IV is about +80% speed, which is above the 50% caps in section 9. The buffs must be rebuilt as attribute modifiers that obey the caps.
- **Starting test values** (they leave room under the caps for other sources):

| | Conduit | Ascendancy |
|---|---|---|
| Offensive bonus | +10% | +20% |
| Movement speed | +20% | +35% |
| Damage reduction | +15% | +25% |
| Mining speed | +25% | +50% |
| Regeneration | Small | Larger |

- Both turn off when the player dies (section 10).

## 8. Domains

There are two separate domains: Graveyard for necromancy and Inner World for emotion-based power. They cannot be active simultaneously.

### 8.1 Graveyard — necromancy domain

**Agreed identity:** Graveyard strengthens the player's deployed undead.

**Working effects**

- Increases undead offensive power.
- Improves undead durability.
- Improves movement speed and responsiveness.
- Improves recovery for undead with regeneration abilities.
- Applies to the player's own bound undead that are physically deployed in the world. Undead stored in Purgatory are not affected.
- Graveyard is toggleable and continuously drains Resolve while active.
- Graveyard does not itself generate Rot.

**Open / balance work**

- Radius and any progression-based range increases. (The datapack used 100 blocks.)
- Exact buff amounts and Resolve drain.
- Whether and how the domain scales with mastery.

### 8.2 Inner World — emotion domain

**Agreed identity:** Inner World is a domain shaped by the player's currently active emotion. It enhances the player and is separate from necromancy.

**General mechanics**

- Requires full Resolve to activate. "Full" means full of the currently available maximum (maximum minus any portion locked by the Eidolon). *(Working proposal for the clarification.)*
- Drains Resolve while active and ends when the player deactivates it or Resolve is depleted.
- Creates an area around the player.
- The currently active emotion determines the domain's theme and effects. It does not automatically select the highest-level emotion.
- Higher emotion ranks strengthen the domain; EX is the strongest manifestation.
- Inner World can coexist with Vigor and Conduit/Ascendancy.
- Inner World cannot coexist with Graveyard.
- Environmental visuals are primarily presentation and gameplay effects; the domain should not permanently alter or destroy the actual Minecraft terrain.

**Emotional manifestations and working effects**

| Emotion | Domain appearance | Primary effects |
|---|---|---|
| **Grief** | **Endless Rain** — a desolate battlefield beneath constant rain. | Reduces incoming damage, improves knockback resistance and survivability; higher ranks may extend weaker protection to nearby allies. |
| **Fear** | **Dark Fog** — the battlefield is obscured by supernatural darkness and fog. | Improves movement and evasiveness, makes enemies less effective at detecting/pursuing the player, and may reward attacks against unaware enemies. |
| **Calm** | **Stillwater** — a quiet, nearly motionless environment. | Reduces negative status-effect duration, improves cooldown recovery and Resolve efficiency, and increases resistance to hostile effects. |
| **Rage** | **Burning Battlefield** — a fiery warzone. | Improves the player's attack damage, attack speed, and offensive ability performance; higher ranks add stronger offensive effects. |

Exact effect values, radius, drain rate, duration, and rank-specific upgrades remain open for balancing.

## 9. Power interaction and stacking rules

The following stacking direction was accepted to prevent combinations from scaling uncontrollably:

- Different offensive percentage bonuses from mod powers add together rather than multiplying each other.
- Conduit and Ascendancy cannot stack; Ascendancy replaces Conduit.
- Vigor can coexist with Conduit or Ascendancy.
- Inner World can coexist with Vigor and Conduit or Ascendancy.
- Graveyard and Inner World cannot coexist. Activating one deactivates the other.
- The Eidolon and the player's undead can coexist.
- Only one Eidolon can be active at a time.
- Mod-based defensive damage-reduction bonuses add together, with a proposed cap of 50%. Vanilla armor continues to work normally.
- Mod-based movement-speed bonuses add together, with a proposed cap of +50%.
- Regeneration bonuses are combined under a cap to be determined.
- Eidolon and undead companion damage are treated independently; their attacks do not automatically multiply the player's own damage.

**Working proposals (new)**

- **Offense cap:** the added pool of offensive percentage bonuses (Conduit, Ascendancy, Fury, Rage's Inner World, and similar) has a proposed cap of **+100%**.
- **Impact is separate:** the Impact ring multiplier is the base multiplier on the player's own attack and is not part of the added pool. Its size is limited by the ring thresholds and the per-attack cost (section 3.1). Total damage can therefore reach about 8× baseline at the extreme, which must be tested.
- **Implementation rule:** every mod bonus is applied as an attribute modifier under our own control, not as a vanilla potion effect, so that the caps can work. This applies to Vigor, Conduit, Ascendancy, and the domains.

The caps and exact stacking calculations should be tested during balancing, but the additive-not-multiplicative rule is the agreed direction.

## 10. Death and respawn (new)

**Agreed**

- **No extra death penalty** beyond vanilla item loss (revision 4). The rules below stay as they are.
- **Maximum Resolve is kept.** Dying does not reduce it.
- **Current Resolve is unchanged.** The player respawns with the same amount they had when they died.
- **Impact placed on something disappears.** Any Impact that was applied to an item, projectile, or other object is gone. Impact training and mastery stages are kept.
- **Undead despawn and return to Purgatory storage.** They stay bound.
- **The Eidolon despawns.** The player summons it again as usual.

**Working proposal**

- Earned Impact rings are kept, since only Impact placed on something disappears.
- Emotion progress and ranks are kept.
- Rot is kept (it is tied to bound undead).
- All toggled powers turn off: Vigor, Conduit, Ascendancy, Graveyard, and Inner World.

## 11. Current implementation order

The working build order is:

1. Core player data, Resolve resource, HUD, keybinds, saving, and death handling.
2. Vigor.
3. Impact rings, thresholds, per-attack cost, and basic applications.
4. Impact training and mastery stages, including Rupture and Quake.
5. Necromancy foundation: Harvest, soul ranks, Call, Oath, Serve, Purgatory, and deployment (with the deployed cap).
6. Rot (Burden and Stain) and its cleansing loop.
7. Graveyard domain.
8. Eidolon forms, emotion progression, radial selection, and their abilities.
9. Reimplement Conduit and Ascendancy from the datapack prototype in Java, using the rules in section 7.
10. Inner World and its four emotional manifestations.
11. Visuals, sound, particles, animation, and polish after the underlying mechanics work.

Test each major stage before building the next one.

## 12. Current open decisions and balance tasks

This list is intentionally separate from the agreed concepts. These items are not blockers to the design direction, but they need decisions or testing before implementation is considered complete.

### Resolve and Vigor
- Resolve growth formula, out-of-combat growth rate, and combat detection rules.
- Passive/combat/low-health regeneration rates.
- Vigor's exact defensive and movement bonuses, drain, and activation threshold.

### Impact
- Final Resolve thresholds, per-attack cost value, and fixed damage multipliers for each ring.
- Exact ring-building and decay/persistence behavior during and after combat.
- Training requirements for Infusion, Imbuement, Projection, and Manifestation.
- Rupture range, cost, damage, target limits, and collision/obstruction rules.
- Quake radius, cost, damage, cooldown, and terrain behavior.

### Eidolon
- Resolve lock amount for an active Eidolon and whether it scales with emotion rank.
- Eidolon health pool and the cooldown after it is defeated.
- Emotion progress amounts per rank and per trigger.
- Exact Shared Burden transfer amount and damage calculation.
- Hearthshell and World's Shelter barrier health, reduction, radius, duration, cost, and cooldown.
- Dread Scent detection parameters and Black Pursuit/Wild Hunt numbers.
- Serenity, Merciful Current, and Stillwater Sanctuary healing and cleansing values.
- Fury accumulation/decay and Cinder Dive/Rising Inferno numbers.
- Emotion switching cooldown and precise summon/deployment behavior.

### Necromancy and Rot
- Health thresholds for the seven undead ranks.
- Call success rates by rank and exact attempt rules.
- Resolve cost to deploy and revive undead.
- Deployed undead cap (starting test value 20).
- Exact Serve commands and the detailed conditions for Swap and Override.
- Smite interaction and permanent-destruction rules.
- Rot values: Burden per rank, Stain per revival, consequence thresholds, and cleansing materials/costs.
- Check how fast Burden grows over a long game, since it cannot be cleansed. Releasing an undead should stay easy and clearly shown in the UI.

### Graveyard, Inner World, and borrowed power
- Graveyard radius, buff values, Resolve drain, and progression.
- Inner World radius, Resolve drain, rank-by-rank effects, and exact durations/termination rules.
- Conduit and Ascendancy: Resolve drain values, the Eidolon's ally tiers, and final buff numbers under the caps.
- Final stacking caps (the offense cap especially) and edge cases for combined effects.

### Balance testing (later)
- Test Impact ring 5 plus the full offense pool against the Wither and the Ender Dragon (about 8x baseline at the extreme).
- Decide whether Impact multiplies enchantment damage or only base damage.

### Project-wide
- HUD presentation, keybind layout, visual/audio direction, and accessibility options.

---

## 13. Agreed terminology reference

| Earlier name / description | Current name |
|---|---|
| Main resource | Resolve |
| Shin (then Anima) | **Vigor** |
| Mang | **Impact** |
| Aura (Monarch's Aura) | **Conduit** |
| Dark Mantle (Monarch's Dark Mantle) | **Ascendancy** |
| Shadow/undead corruption | **Rot** |
| Soul acquisition | **Harvest** |
| Attempting to raise a soul | **Call** |
| Commanding an existing undead | **Serve** |
| Binding/keeping an undead | **Oath** |
| Undead storage dimension | **Purgatory** |
| Shadow Exchange | **Swap** |
| Undead Rule | **Override** |
| Shadows Domain | **Graveyard** |
| Mind Domain | **Inner World** |
| Companion | **Eidolon** |
| Beginner melee Impact | **Infusion** |
| Impact on other objects | **Imbuement** |
| Air shockwave mastery | **Projection** |
| Environmental Impact mastery | **Manifestation** |

**Emotion progression:** I, II, III, IV, V, EX.  
**Eidolon forms:** Grief — Giant Tortoise; Fear — Black Shuck; Calm — Qilin; Rage — Phoenix.  
**Undead ranks:** Thrall, Husk, Wight, Wraith, Revenant, Abomination, Calamity.
