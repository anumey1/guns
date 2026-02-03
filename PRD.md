# Product Requirements Document (PRD)
# Guns - Top-Down 2D RPG Gun Fighter Game

**Version:** 1.0
**Date:** February 1, 2026
**Platform:** Android
**Package:** com.dicereligion.guns

---

## 1. Executive Summary

**Guns** is a top-down 2D RPG-style gun fighter game for Android. The player controls a character who must survive waves of ghost enemies by shooting them with bullets. The game features touch-based controls with a virtual D-pad for movement and action buttons for shooting and running. Inspired by the movement mechanics of Dragon Ball: Legacy of Goku 2 (GBA).

---

## 2. Project Context

### 2.1 Development Environment
- **Project Location:** `/Users/anumey/Work/Android/Guns`
- **Build System:** Gradle 8.13 with Kotlin DSL
- **Android Gradle Plugin:** 8.13.2
- **Kotlin Version:** 2.0.21
- **UI Framework:** Jetpack Compose
- **Min SDK:** 30 (Android 11)
- **Target SDK:** 36 (Android 15)
- **Compile SDK:** 36 (Android 15)

### 2.2 Development Workflow
1. Code changes made via terminal
2. Build using `./gradlew assembleDebug`
3. Install via `adb install -r app/build/outputs/apk/debug/app-debug.apk`
4. Test on physical device
5. Iterate based on feedback

### 2.3 Existing Project Structure
```
app/src/main/java/com/dicereligion/guns/
├── MainActivity.kt          # Entry point (to be modified)
└── ui/theme/
    ├── Color.kt
    ├── Theme.kt
    └── Type.kt

app/src/main/res/
├── drawable/
├── mipmap-*/
├── values/
└── xml/
```

### 2.4 Files to Create/Modify
**New Files Required:**
```
app/src/main/java/com/dicereligion/guns/
├── game/
│   ├── GameView.kt              # Main game canvas/rendering
│   ├── GameEngine.kt            # Game loop and logic
│   ├── GameState.kt             # Game state management
│   ├── entities/
│   │   ├── Entity.kt            # Base entity class
│   │   ├── Player.kt            # Player entity
│   │   ├── Ghost.kt             # Base ghost class
│   │   ├── RangedGhost.kt       # Type 1 ghost
│   │   ├── MeleeGhost.kt        # Type 2 ghost
│   │   └── BossGhost.kt         # Type 3 ghost (boss)
│   ├── projectiles/
│   │   ├── Projectile.kt        # Base projectile
│   │   ├── Bullet.kt            # Player bullet
│   │   ├── ChargedBullet.kt     # Player charged shot
│   │   └── GhostProjectile.kt   # Ghost projectile
│   ├── ui/
│   │   ├── GameHUD.kt           # HUD elements (HP, bullets)
│   │   ├── DPad.kt              # Virtual D-pad control
│   │   └── ActionButtons.kt     # A and B buttons
│   └── utils/
│       ├── CollisionDetector.kt # Collision detection
│       └── SpriteManager.kt     # Sprite/graphics management
```

**Files to Modify:**
- `MainActivity.kt` - Integrate game view
- `AndroidManifest.xml` - Add screen orientation lock, keep screen on

---

## 3. Game Design Specifications

### 3.1 Game Type
- **Genre:** Top-down 2D RPG-style shooter
- **Perspective:** Top-down view
- **Style:** Retro/pixel art (GBA-inspired)
- **Inspiration:** Dragon Ball: Legacy of Goku 2 (GBA) - movement mechanics

### 3.2 Screen Layout

```
┌─────────────────────────────────────────────────────────┐
│  [HP: ███████░░░ 70/100]              [Bullets: 30]     │
│                                                         │
│                                                         │
│                                                         │
│                    ┌─────────┐                          │
│                    │  GHOST  │                          │
│                    │ [HP BAR]│                          │
│                    └─────────┘                          │
│                                                         │
│                    ┌─────────┐                          │
│                    │ PLAYER  │                          │
│                    └─────────┘                          │
│                                                         │
│    ┌───┐                                    ┌───┐       │
│    │ ▲ │                                    │ A │       │
│  ┌─┴───┴─┐                              ┌───┴───┴───┐   │
│  │◄     ►│                              │ A       B │   │
│  └─┬───┬─┘                              └───┬───┬───┘   │
│    │ ▼ │                                    │ B │       │
│    └───┘                                    └───┘       │
│   D-PAD                              ACTION BUTTONS     │
│ (Semi-transparent)                  (Semi-transparent)  │
└─────────────────────────────────────────────────────────┘
```

---

## 4. Player Specifications

### 4.1 Player Attributes
| Attribute | Value | Notes |
|-----------|-------|-------|
| Health Points (HP) | 100 | Starting health |
| Bullets | 30 | Starting ammunition |
| Movement Speed | 1.0x (base) | Normal walking speed |
| Running Speed | 1.5x - 2.0x | When holding B button |
| Facing Directions | 4 | Up, Down, Left, Right |

### 4.2 Player Actions

#### Movement (D-Pad)
- **Up:** Move player upward, face up
- **Down:** Move player downward, face down
- **Left:** Move player left, face left
- **Right:** Move player right, face right
- **Diagonal:** Support diagonal movement (combining directions)

#### A Button - Shoot
| Action | Trigger | Damage | Bullet Cost |
|--------|---------|--------|-------------|
| Normal Shot | Tap A | 5 points | 1 bullet |
| Charged Shot | Hold A for 2 seconds | 15 points | 1 bullet |

- Bullet fires in the direction player is currently facing
- Visual indicator for charge buildup (optional glow/pulse)
- Sound/haptic feedback on release of charged shot

#### B Button - Run
| Action | Trigger | Effect |
|--------|---------|--------|
| Run | Hold B | Speed increases to 1.5x - 2.0x |
| Walk | Release B | Speed returns to 1.0x |

- Can shoot while running
- Running consumes no resources

---

## 5. Enemy Specifications

### 5.1 Ghost Types Overview

| Type | Name | HP | Attack Style | Behavior |
|------|------|-----|--------------|----------|
| 1 | Ranged Ghost | 15 | Projectile | Keeps distance, shoots at player |
| 2 | Melee Ghost | 15 | Melee | Chases player, attacks in close range |
| 3 | Boss Ghost | 30 | Both | Alternates between ranged and melee |

### 5.2 Type 1: Ranged Ghost
- **Health:** 15 HP
- **Attack Type:** Projectile
- **Attack Damage:** 10 HP per hit
- **Attack Range:** Long range (shoots across screen)
- **Attack Cooldown:** 2-3 seconds between shots
- **Movement:** Slow, tries to maintain distance from player
- **Behavior:**
  - Retreats when player gets too close
  - Aims and shoots projectiles at player position
  - Projectiles travel in straight line

### 5.3 Type 2: Melee Ghost
- **Health:** 15 HP
- **Attack Type:** Melee (close range)
- **Attack Damage:** 15 HP per hit
- **Attack Range:** Must touch/collide with player
- **Attack Cooldown:** 1 second between attacks
- **Movement:** Fast, aggressively chases player
- **Behavior:**
  - Always moves toward player
  - Attacks on collision/proximity
  - More aggressive than ranged ghost

### 5.4 Type 3: Boss Ghost
- **Health:** 30 HP
- **Attack Type:** Both ranged and melee
- **Ranged Damage:** 10 HP per hit
- **Melee Damage:** 20 HP per hit
- **Movement:** Medium speed
- **Behavior:**
  - Switches between ranged and melee based on distance
  - Uses ranged attack when far from player
  - Uses melee attack when close to player
  - More unpredictable movement pattern
  - Larger visual size than regular ghosts

### 5.5 Enemy HP Display
- HP bar displayed above each ghost's head
- Bar width proportional to remaining HP percentage
- Color gradient: Green (full) → Yellow (half) → Red (low)
- HP bar visible at all times
- HP bar disappears when ghost dies

### 5.6 Loot Drops
When a ghost dies:
- **Drop:** Bullets
- **Amount:** Random between 10-30 bullets
- **Pickup:** Automatic when player walks over
- **Visual:** Bullet icon/sprite on ground

---

## 6. Controls Specifications

### 6.1 D-Pad (Left Side)
- **Position:** Bottom-left corner of screen
- **Size:** ~150dp diameter
- **Opacity:** 50% (semi-transparent)
- **Design:** Classic cross/plus-shaped D-pad
- **Touch Areas:**
  - Up zone: Top section
  - Down zone: Bottom section
  - Left zone: Left section
  - Right zone: Right section
  - Diagonal zones: Corner intersections

### 6.2 Action Buttons (Right Side)
- **Position:** Bottom-right corner of screen
- **Size:** ~60dp diameter each
- **Opacity:** 50% (semi-transparent)
- **Layout:**
  - A button: Lower position or right
  - B button: Upper position or left

#### A Button Behavior
```
Touch Down → Start charge timer
            → Fire normal shot immediately if quick tap

Touch Hold → Accumulate charge
           → Visual feedback (glow/pulse)
           → At 2 seconds: Fully charged indicator

Touch Up → If held < 2 seconds: Fire normal shot (if not already fired)
        → If held >= 2 seconds: Fire charged shot
```

#### B Button Behavior
```
Touch Down → Set running = true
           → Multiply movement speed by 1.5-2.0x

Touch Up → Set running = false
        → Reset movement speed to 1.0x
```

---

## 7. HUD (Heads-Up Display)

### 7.1 Top-Right Corner Display
```
┌────────────────────────────┐
│  HP: 70/100  █████████░░░  │
│  Bullets: 30 🔫             │
└────────────────────────────┘
```

### 7.2 Health Display
- Numeric display: "HP: [current]/[max]"
- Visual health bar
- Color coding:
  - Green: > 60%
  - Yellow: 30-60%
  - Red: < 30%
  - Flashing red: < 10%

### 7.3 Bullet Counter
- Numeric display: "Bullets: [count]"
- Warning color when low (< 10 bullets)
- Flash/pulse when out of ammo

---

## 8. Game Mechanics

### 8.1 Collision Detection
- Player-Enemy collision: Player takes damage
- Player-Enemy projectile: Player takes damage
- Player bullet-Enemy: Enemy takes damage
- Player-Loot: Player collects loot

### 8.2 Projectile Mechanics

#### Player Bullets
| Property | Normal Shot | Charged Shot |
|----------|-------------|--------------|
| Damage | 5 | 15 |
| Speed | Fast | Fast |
| Size | Small | Larger (1.5x-2x) |
| Visual | Simple bullet | Glowing/energy bullet |
| Piercing | No | No |

#### Ghost Projectiles
- Speed: Medium (player can dodge)
- Damage: 10 HP
- Visual: Distinct from player bullets (different color)

### 8.3 Movement Mechanics (Legacy of Goku 2 Style)
- Smooth, responsive 8-directional movement
- Player sprite changes based on facing direction
- Running animation when B held
- Idle animation when stationary
- Attack animation when shooting

### 8.4 Game Flow
1. Game starts with player in center
2. Ghosts spawn from edges of screen
3. Player must kill ghosts to survive and gain bullets
4. Game ends when player HP reaches 0
5. Score based on ghosts killed

---

## 9. Visual Design

### 9.1 Art Style
- Retro pixel art (GBA-inspired)
- 16-bit aesthetic
- Clear, readable sprites
- Distinct enemy types

### 9.2 Color Palette
- **Player:** Distinct color (blue/green)
- **Ranged Ghost (Type 1):** Blue/purple tint
- **Melee Ghost (Type 2):** Red/orange tint
- **Boss Ghost (Type 3):** Dark/black with glow
- **Player Bullets:** Yellow/gold
- **Charged Bullets:** Bright white/blue glow
- **Ghost Projectiles:** Red/purple

### 9.3 Background
- Simple arena/dungeon floor
- Non-distracting pattern
- Clear visibility for all entities

---

## 10. Audio Design (Optional - Phase 2)

### 10.1 Sound Effects
- Shooting sound
- Charged shot sound (charge-up + release)
- Enemy hit sound
- Enemy death sound
- Player hit sound
- Player death sound
- Bullet pickup sound
- Running footsteps

### 10.2 Music
- Background loop during gameplay
- Game over music

---

## 11. Technical Implementation

### 11.1 Game Loop
```kotlin
while (gameRunning) {
    processInput()      // Handle touch input
    updateGameState()   // Update positions, check collisions
    render()            // Draw frame
    Thread.sleep(16)    // ~60 FPS
}
```

### 11.2 Rendering Approach
- Use Jetpack Compose Canvas for 2D rendering
- Or custom SurfaceView for performance
- Target 60 FPS

### 11.3 Touch Input Handling
- Multi-touch support (D-pad + buttons simultaneously)
- Touch zones for each control element
- Track touch state (pressed/released/held)

### 11.4 State Management
```kotlin
data class GameState(
    val player: Player,
    val enemies: List<Ghost>,
    val playerBullets: List<Bullet>,
    val enemyProjectiles: List<Projectile>,
    val lootDrops: List<LootDrop>,
    val isGameOver: Boolean,
    val score: Int
)
```

---

## 12. Development Phases

### Phase 1: Core Foundation
- [ ] Set up game canvas/view
- [ ] Implement game loop
- [ ] Create player entity with movement
- [ ] Implement D-pad controls
- [ ] Add basic rendering

### Phase 2: Player Actions
- [ ] Implement A button (normal shot)
- [ ] Implement charged shot mechanic
- [ ] Implement B button (running)
- [ ] Add bullet management
- [ ] Add HUD (HP and bullets display)

### Phase 3: Enemies
- [ ] Create base Ghost class
- [ ] Implement Type 1 (Ranged Ghost)
- [ ] Implement Type 2 (Melee Ghost)
- [ ] Implement Type 3 (Boss Ghost)
- [ ] Add enemy HP bars
- [ ] Implement enemy AI/behavior

### Phase 4: Combat System
- [ ] Implement collision detection
- [ ] Handle bullet-enemy collisions
- [ ] Handle enemy-player collisions
- [ ] Handle projectile-player collisions
- [ ] Implement damage system
- [ ] Add loot drops

### Phase 5: Polish
- [ ] Add death animations
- [ ] Implement game over screen
- [ ] Add score system
- [ ] Polish visual effects
- [ ] Performance optimization

### Phase 6: Audio (Optional)
- [ ] Add sound effects
- [ ] Add background music

---

## 13. Testing Checklist

### Controls
- [ ] D-pad responds to all 8 directions
- [ ] A button fires immediately on tap
- [ ] A button charges correctly over 2 seconds
- [ ] B button increases movement speed
- [ ] Controls work simultaneously (move + shoot + run)

### Player
- [ ] Player moves at correct speeds
- [ ] Player faces correct direction
- [ ] Bullets fire in facing direction
- [ ] Normal shot deals 5 damage
- [ ] Charged shot deals 15 damage
- [ ] Starting bullets = 30
- [ ] Starting HP = 100

### Enemies
- [ ] Type 1 shoots projectiles
- [ ] Type 2 chases and attacks melee
- [ ] Type 3 uses both attack types
- [ ] All types have 15/15/30 HP respectively
- [ ] HP bars display correctly
- [ ] Enemies drop 10-30 bullets on death

### HUD
- [ ] HP displays correctly (top right)
- [ ] Bullet count displays correctly (top right)
- [ ] HP bar updates on damage
- [ ] Bullet count updates on pickup/shoot

### General
- [ ] Game runs at stable frame rate
- [ ] No crashes or freezes
- [ ] Touch controls are responsive
- [ ] Semi-transparent controls don't obstruct gameplay

---

## 14. Build & Deploy Commands

### Build Debug APK
```bash
cd /Users/anumey/Work/Android/Guns
./gradlew assembleDebug
```

### Install via ADB
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### View Logs
```bash
adb logcat | grep "com.dicereligion.guns"
```

### Uninstall (if needed)
```bash
adb uninstall com.dicereligion.guns
```

---

## 15. Success Criteria

The game is considered complete when:
1. Player can move in all 8 directions using D-pad
2. Normal and charged shots work correctly
3. Running with B button works correctly
4. All 3 ghost types function as specified
5. HUD displays HP and bullets correctly
6. Collision and damage system works
7. Loot drops work correctly
8. Game runs smoothly without crashes
9. Controls are responsive and intuitive
10. Game provides challenge and enjoyment

---

## Appendix A: Entity Sizes (Relative)

| Entity | Width | Height | Notes |
|--------|-------|--------|-------|
| Player | 32dp | 32dp | Base size |
| Ranged Ghost | 32dp | 32dp | Same as player |
| Melee Ghost | 28dp | 28dp | Slightly smaller |
| Boss Ghost | 48dp | 48dp | 1.5x player size |
| Normal Bullet | 8dp | 8dp | Small |
| Charged Bullet | 12dp | 12dp | Larger than normal |
| Ghost Projectile | 10dp | 10dp | Slightly larger than bullet |

---

## Appendix B: Damage Reference

| Source | Target | Damage |
|--------|--------|--------|
| Normal Shot | Any Ghost | 5 HP |
| Charged Shot | Any Ghost | 15 HP |
| Ghost Projectile | Player | 10 HP |
| Ranged Ghost Melee | Player | N/A (ranged only) |
| Melee Ghost Attack | Player | 15 HP |
| Boss Ghost Projectile | Player | 10 HP |
| Boss Ghost Melee | Player | 20 HP |

---

## Appendix C: Speed Reference

| Entity/State | Speed Multiplier |
|--------------|------------------|
| Player (walking) | 1.0x |
| Player (running) | 1.5x - 2.0x |
| Ranged Ghost | 0.5x (slow) |
| Melee Ghost | 1.2x (fast) |
| Boss Ghost | 0.8x (medium) |
| Player Bullet | 3.0x |
| Ghost Projectile | 2.0x |

---

*End of PRD*
