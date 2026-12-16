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
        val xpBonus: Int
    )

    val rewardPool: List<RewardBlueprint> = listOf(
        RewardBlueprint(
            title = "Squeaky Star Toy",
            description = "Ace squeaked this for 5 minutes straight in your honor.",
            badgeKey = "toy",
            xpBonus = 40
        ),
        RewardBlueprint(
            title = "Honey Bone Biscuit",
            description = "Small consistent steps mean extra crunchy treats for Ace!",
            badgeKey = "bone",
            xpBonus = 50
        ),
        RewardBlueprint(
            title = "Sunbeam Belly Rub",
            description = "Warm morning light and a very happy, relaxed pup.",
            badgeKey = "sun",
            xpBonus = 55
        ),
        RewardBlueprint(
            title = "Golden Collar Tag",
            description = "Progress doesn't have to be loud to make Ace proud.",
            badgeKey = "tag",
            xpBonus = 60
        ),
        RewardBlueprint(
            title = "Plush Cloud Bed",
            description = "A reminder to pause, breathe, and rest with your buddy.",
            badgeKey = "bed",
            xpBonus = 65
        ),
        RewardBlueprint(
            title = "Champion Tennis Ball",
            description = "Tiny wins build giant tail wags—keep going gently!",
            badgeKey = "ball",
            xpBonus = 75
        )
    )

    val positiveAffirmations: List<String> = listOf(
        "Tiny step done! Ace is excited about those treats!",
        "Gentle momentum! Look at Ace's ears perk up.",
        "You broke through the friction—Ace is glowing with pride!",
        "One small win, zero pressure. Treats added!",
        "Ace's mood just brightened up!",
        "Every micro-step makes today lighter for both of you."
    )
}
