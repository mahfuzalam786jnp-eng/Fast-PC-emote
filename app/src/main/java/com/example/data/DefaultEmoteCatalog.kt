package com.example.data

import com.example.model.Emote
import com.example.model.EmoteRarity
import com.example.model.PreviewMediaType

object DefaultEmoteCatalog {

    val builtInCategories: List<String> = listOf(
        "All",
        "Dance",
        "Funny",
        "Victory",
        "Legendary",
        "Rare",
        "Epic",
        "Popular",
        "Trending",
        "New"
    )

    val starterEmotes: List<Emote> = listOf(
        Emote(
            id = "booyah_crown",
            name = "Booyah Crown",
            description = "Signature championship fist-pump with neon shockwave burst and golden victory flare.",
            category = "Victory",
            rarity = EmoteRarity.LEGENDARY.name,
            previewMediaType = PreviewMediaType.STAGE.raw,
            stagePreset = "victory_pro",
            durationSec = 6L,
            popularFlag = true,
            trendingFlag = true,
            newFlag = false,
            featuredFlag = true,
            starterOnly = true
        ),
        Emote(
            id = "dragon_ascent",
            name = "Dragon Ascent",
            description = "Summon a blazing gold dragon aura across the tactical arena before the final strike.",
            category = "Legendary",
            rarity = EmoteRarity.LEGENDARY.name,
            previewMediaType = PreviewMediaType.STAGE.raw,
            stagePreset = "legendary_aura",
            durationSec = 8L,
            popularFlag = true,
            trendingFlag = true,
            newFlag = true,
            featuredFlag = true,
            starterOnly = true
        ),
        Emote(
            id = "cyber_freeze",
            name = "Cyber Freeze",
            description = "High-tempo street-tactical one-hand freeze with neon laser trails and floor pulse.",
            category = "Dance",
            rarity = EmoteRarity.EPIC.name,
            previewMediaType = PreviewMediaType.STAGE.raw,
            stagePreset = "tactical_dance",
            durationSec = 7L,
            popularFlag = true,
            trendingFlag = true,
            newFlag = false,
            featuredFlag = true,
            starterOnly = true
        ),
        Emote(
            id = "apex_salute",
            name = "Apex Salute",
            description = "Crisp squad-leader tactical salute locked with emerald HUD crosshairs.",
            category = "Victory",
            rarity = EmoteRarity.RARE.name,
            previewMediaType = PreviewMediaType.STAGE.raw,
            stagePreset = "victory_pro",
            durationSec = 5L,
            popularFlag = true,
            trendingFlag = false,
            newFlag = false,
            featuredFlag = false,
            starterOnly = true
        ),
        Emote(
            id = "neon_shuffle",
            name = "Neon Shuffle",
            description = "Rapid footwork groove synced to battle-lobby basslines.",
            category = "Dance",
            rarity = EmoteRarity.RARE.name,
            previewMediaType = PreviewMediaType.STAGE.raw,
            stagePreset = "tactical_dance",
            durationSec = 6L,
            popularFlag = true,
            trendingFlag = true,
            newFlag = true,
            featuredFlag = false,
            starterOnly = true
        ),
        Emote(
            id = "phantom_laugh",
            name = "Phantom Laugh",
            description = "Mocking tactical taunt after a clutch 1v4 squad wipe.",
            category = "Funny",
            rarity = EmoteRarity.EPIC.name,
            previewMediaType = PreviewMediaType.STAGE.raw,
            stagePreset = "victory_pro",
            durationSec = 5L,
            popularFlag = true,
            trendingFlag = false,
            newFlag = false,
            featuredFlag = false,
            starterOnly = true
        ),
        Emote(
            id = "gold_overdrive",
            name = "Gold Overdrive",
            description = "Full-armor energy surge unleashing championship sparks on impact.",
            category = "Epic",
            rarity = EmoteRarity.EPIC.name,
            previewMediaType = PreviewMediaType.STAGE.raw,
            stagePreset = "legendary_aura",
            durationSec = 7L,
            popularFlag = false,
            trendingFlag = true,
            newFlag = true,
            featuredFlag = false,
            starterOnly = true
        ),
        Emote(
            id = "glitch_dab",
            name = "Glitch Flex",
            description = "Playful cyber-glitch flex with staggered neon hologram rings.",
            category = "Funny",
            rarity = EmoteRarity.COMMON.name,
            previewMediaType = PreviewMediaType.STAGE.raw,
            stagePreset = "tactical_dance",
            durationSec = 4L,
            popularFlag = false,
            trendingFlag = false,
            newFlag = true,
            featuredFlag = false,
            starterOnly = true
        ),
        Emote(
            id = "titan_roar",
            name = "Titan Roar",
            description = "Heavy battle cry resonating across the hexagonal arena grid.",
            category = "Legendary",
            rarity = EmoteRarity.LEGENDARY.name,
            previewMediaType = PreviewMediaType.STAGE.raw,
            stagePreset = "legendary_aura",
            durationSec = 8L,
            popularFlag = true,
            trendingFlag = true,
            newFlag = false,
            featuredFlag = true,
            starterOnly = true
        ),
        Emote(
            id = "volt_step",
            name = "Volt Step",
            description = "Electric precision step combo tuned for post-match highlight reels.",
            category = "Dance",
            rarity = EmoteRarity.RARE.name,
            previewMediaType = PreviewMediaType.STAGE.raw,
            stagePreset = "tactical_dance",
            durationSec = 5L,
            popularFlag = false,
            trendingFlag = true,
            newFlag = true,
            featuredFlag = false,
            starterOnly = true
        ),
        Emote(
            id = "sniper_chill",
            name = "Sniper Chill",
            description = "Cool, unbothered visor-check gesture after a long-range elimination.",
            category = "Rare",
            rarity = EmoteRarity.RARE.name,
            previewMediaType = PreviewMediaType.STAGE.raw,
            stagePreset = "victory_pro",
            durationSec = 5L,
            popularFlag = false,
            trendingFlag = false,
            newFlag = false,
            featuredFlag = false,
            starterOnly = true
        ),
        Emote(
            id = "arena_champion",
            name = "Arena Champion",
            description = "Grand finals championship spotlight stance with twin gold beams.",
            category = "Victory",
            rarity = EmoteRarity.LEGENDARY.name,
            previewMediaType = PreviewMediaType.STAGE.raw,
            stagePreset = "hero_stage",
            durationSec = 7L,
            popularFlag = true,
            trendingFlag = false,
            newFlag = true,
            featuredFlag = true,
            starterOnly = true
        )
    )
}
