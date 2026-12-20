package com.example.data.model

object StarterTemplates {
    val allTemplates: List<ChoreTemplate> = listOf(
        ChoreTemplate(
            id = "tpl_water_hydrate",
            title = "2-Minute Mind & Space Reset",
            category = "Self-Care",
            iconKey = "spa",
            energyLevel = EnergyLevel.LOW,
            encouragingNote = "Zero heavy lifting—just a gentle nudge to help you get started.",
            steps = listOf(
                TemplateStep("Take three slow, deep breaths right where you are", "30 sec"),
                TemplateStep("Grab one glass or bottle of water and take a sip", "30 sec"),
                TemplateStep("Put just 2 stray items into a basket or trash", "1 min")
            )
        ),
        ChoreTemplate(
            id = "tpl_kitchen_sink",
            title = "Gentle Kitchen Sink Reset",
            category = "Kitchen",
            iconKey = "kitchen",
            energyLevel = EnergyLevel.LOW,
            encouragingNote = "You don't have to wash everything—just clearing space helps.",
            steps = listOf(
                TemplateStep("Carry 3 dishes from around the room to the sink", "1 min"),
                TemplateStep("Run warm soapy water over the stacked bowls", "1 min"),
                TemplateStep("Wash just 3 easy items (cups or spoons)", "2 min"),
                TemplateStep("Wipe the small counter patch next to the sink", "1 min")
            )
        ),
        ChoreTemplate(
            id = "tpl_bedroom_rescue",
            title = "Cozy Bed & Floor Rescue",
            category = "Bedroom",
            iconKey = "bed",
            energyLevel = EnergyLevel.LOW,
            encouragingNote = "A softer surface makes resting easier for both of you tonight.",
            steps = listOf(
                TemplateStep("Toss worn clothes into the hamper or one pile", "1 min"),
                TemplateStep("Straighten just the top blanket and fluff one pillow", "1 min"),
                TemplateStep("Clear one small corner of your nightstand", "1 min")
            )
        ),
        ChoreTemplate(
            id = "tpl_laundry_soft",
            title = "No-Overwhelm Laundry",
            category = "Laundry",
            iconKey = "laundry",
            energyLevel = EnergyLevel.STEADY,
            encouragingNote = "Done is better than folded perfectly.",
            steps = listOf(
                TemplateStep("Gather clothes from the bed or chair into a basket", "2 min"),
                TemplateStep("Start one small wash load (skip sorting perfection)", "2 min"),
                TemplateStep("Move clean clothes into a clean basket", "1 min"),
                TemplateStep("Fold or hang just your 5 favorite items", "3 min")
            )
        ),
        ChoreTemplate(
            id = "tpl_desk_clear",
            title = "Desk & Focus Clear-Out",
            category = "Workspace",
            iconKey = "desk",
            energyLevel = EnergyLevel.STEADY,
            encouragingNote = "Clearing 12 inches of desk space gives your brain breathing room.",
            steps = listOf(
                TemplateStep("Collect empty mugs and snack wrappers", "1 min"),
                TemplateStep("Stack loose papers into one neat pile", "1 min"),
                TemplateStep("Wipe dust from your keyboard and mousepad", "1 min")
            )
        ),
        ChoreTemplate(
            id = "tpl_fresh_shower",
            title = "Low-Spoon Refresh",
            category = "Self-Care",
            iconKey = "shower",
            energyLevel = EnergyLevel.LOW,
            encouragingNote = "A warm rinse or face wash counts completely.",
            steps = listOf(
                TemplateStep("Set a fresh towel and cozy shirt within reach", "1 min"),
                TemplateStep("Rinse with warm water or wash your face", "3 min"),
                TemplateStep("Apply moisturizer or lip balm", "1 min")
            )
        ),
        ChoreTemplate(
            id = "tpl_living_room",
            title = "Living Room 5-Minute Sweep",
            category = "Living Space",
            iconKey = "sofa",
            energyLevel = EnergyLevel.BRIGHT,
            encouragingNote = "Put on one comforting song and stop when it ends.",
            steps = listOf(
                TemplateStep("Fold the throw blanket and straighten couch cushions", "1 min"),
                TemplateStep("Grab a bag and collect visible trash", "2 min"),
                TemplateStep("Return stray remotes, chargers, or books to a tray", "2 min"),
                TemplateStep("Open a curtain or crack a window for fresh air", "30 sec")
            )
        )
    )

    data class RewardBlueprint(
        val title: String,
        val description: String,
        val badgeKey: String,
        val xpBonus: Int,
        val legacyTitle: String? = null
    )

    val rewardPool: List<RewardBlueprint> = listOf(
        RewardBlueprint(
            title = "Companion Star Badge",
            description = "Your companion celebrates this little win with a sparkle.",
            badgeKey = "toy",
            xpBonus = 40,
            legacyTitle = "Squeaky Star Toy"
        ),
        RewardBlueprint(
            title = "Golden Treat Jar",
            description = "Small, consistent steps bring another happy virtual treat.",
            badgeKey = "bone",
            xpBonus = 50,
            legacyTitle = "Honey Bone Biscuit"
        ),
        RewardBlueprint(
            title = "Sunbeam Moment",
            description = "Warm morning light and a peaceful moment for your companion.",
            badgeKey = "sun",
            xpBonus = 55,
            legacyTitle = "Sunbeam Belly Rub"
        ),
        RewardBlueprint(
            title = "Golden Name Tag",
            description = "Progress doesn't have to be loud for your companion to celebrate.",
            badgeKey = "tag",
            xpBonus = 60,
            legacyTitle = "Golden Collar Tag"
        ),
        RewardBlueprint(
            title = "Cloud-Soft Cozy Corner",
            description = "A reminder to pause, breathe, and enjoy a cozy moment together.",
            badgeKey = "bed",
            xpBonus = 65,
            legacyTitle = "Plush Cloud Bed"
        ),
        RewardBlueprint(
            title = "Champion Playtime Token",
            description = "Tiny wins unlock another playful moment. Keep going gently!",
            badgeKey = "ball",
            xpBonus = 75,
            legacyTitle = "Champion Tennis Ball"
        )
    )

    fun firstUnclaimedReward(unlockedTitles: Set<String>): RewardBlueprint? =
        rewardPool.firstOrNull {
            it.title !in unlockedTitles && it.legacyTitle !in unlockedTitles
        }

    val positiveAffirmations: List<String> = listOf(
        "Tiny step done! Treats earned.",
        "Gentle momentum! That was a lovely little win.",
        "You broke through the friction—well done!",
        "One small win, zero pressure. Treats added!",
        "Your companion's mood just brightened up!",
        "Every micro-step makes today lighter for you both."
    )
}
