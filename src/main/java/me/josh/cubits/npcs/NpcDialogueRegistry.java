package me.josh.cubits.npcs;

import me.josh.cubits.Main;
import me.josh.cubits.commands.StarterCommand;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.listeners.StarterListener;
import me.josh.cubits.menus.*;
import me.josh.cubits.menus.shopkeepers.CuriosityGemShop;
import me.josh.cubits.menus.shopkeepers.GeneralStoreMenu;
import me.josh.cubits.menus.shopkeepers.SellItemStore;
import me.josh.cubits.menus.shopkeepers.SetDailyShopStock;
import me.josh.cubits.playerdata.PlayerVariables;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class NpcDialogueRegistry {
    private static final Map<String, List<NpcDialogue>> DIALOGUES_BY_TAG = new LinkedHashMap<>();

    private NpcDialogueRegistry() {
    }

    public static void clear() {
        DIALOGUES_BY_TAG.clear();
    }

    public static void register(String npcTag, NpcDialogue dialogue) {
        if (npcTag == null || npcTag.isBlank() || dialogue == null) {
            return;
        }

        DIALOGUES_BY_TAG.computeIfAbsent(npcTag, ignored -> new ArrayList<>()).add(dialogue);
    }

    public static boolean hasRegisteredDialogue(Entity entity) {
        return getNpcTag(entity) != null;
    }

    public static String getNpcTag(Entity entity) {
        if (entity == null) {
            return null;
        }

        for (String tag : DIALOGUES_BY_TAG.keySet()) {
            if (entity.getScoreboardTags().contains(tag)) {
                return tag;
            }
        }

        return null;
    }

    public static NpcDialogue getDialogueFor(Entity entity, NpcDialogueContext context) {
        String tag = getNpcTag(entity);

        if (tag == null) {
            return null;
        }

        List<NpcDialogue> dialogues = DIALOGUES_BY_TAG.get(tag);

        if (dialogues == null || dialogues.isEmpty()) {
            return null;
        }

        for (NpcDialogue dialogue : dialogues) {
            if (dialogue.passes(context)) {
                return dialogue;
            }
        }

        return null;
    }

    public static void registerDefaults(Main plugin) {
        clear();

        /*
         * Example NPC:
         * Summon with tag npc_guide.
         *
         * First interaction:
         * - Welcome dialogue
         * - Gives 100 coins
         * - Saves flag guide_welcome_rewarded
         *
         * Later interactions:
         * - Different dialogue
         * - No reward
         */
        register("npc_welcome",
                NpcDialogue.builder("Paul")
                        .defaultPitch(1.05F)
                        .lineDelayTicks(45L)
                        .condition(context ->
                                context.getProfile() != null
                                        && !context.getProfile().hasNpcDialogueFlag("welcome_rewarded"))
                        .line("Welcome to the world of Cubits!")
                        .line("I don't think I've seen you around here before.")
                        .line("Follow this path to the left, it should lead you to Professor Cupopop's lab.")
                        .line("He'll be able to help you get started on your Cubit adventure!")
                        .line("Oh, and here. Take these coins to start your adventure.")
                        .endAction(NpcDialogueActions.compound(
                                NpcDialogueActions.giveCoins(50),
                                NpcDialogueActions.markFlag("welcome_rewarded")
                        ))
                        .build()
        );

        register("npc_welcome",
                NpcDialogue.builder("Paul")
                        .defaultPitch(1.05F)
                        .lineDelayTicks(45L)
                        .line("Keep finding Cubits and upgrading your team.")
                        .build()
        );

        /*
         * Example lower-pitched NPC.
         * Summon with tag npc_elder.
         */
        register("npc_guide",
                NpcDialogue.builder("Guide")
                        .defaultPitch(0.95F)
                        .lineDelayTicks(45L)
                        .line("Welcome to Renegade MC!")
                        .line("I'll be your guide to the latest updates around here.")
                        .line("Recently, all sorts of little creatures known as Cubits have been spotted around the islands.")
                        .line("Head over to Cubit Island and speak to Professor Chupopo to start your Cubit journey!")
                        .build()
        );

        register("npc_elder",
                NpcDialogue.builder("Elder")
                        .defaultPitch(0.75F)
                        .lineDelayTicks(55L)
                        .line("The oldest Cubits remember this place.")
                        .line("Listen carefully, and the altar may answer.")
                        .build()
        );

        /*
         * Example high-pitched NPC that opens a menu after dialogue.
         * Summon with tag npc_bait_master.
         */
        register("npc_bait_master",
                NpcDialogue.builder("Fishing Fred")
                        .defaultPitch(1.35F)
                        .lineDelayTicks(35L)
                        .line("Going fishing?")
                        .line("Make sure you equip the right bait first!")
                        .endAction(context -> FishingBaitMenu.openFishingBaitMenu(
                                context.getPlugin(),
                                context.getPlayer(),
                                1
                        ))
                        .build()
        );

        /*
         * Example NPC that opens leaderboard after dialogue.
         * Summon with tag npc_leaderboard.
         */
        register("npc_leaderboard",
                NpcDialogue.builder("Record Keeper")
                        .defaultSound(Sound.ENTITY_VILLAGER_CELEBRATE)
                        .defaultPitch(1.0F)
                        .line("Every great adventurer leaves a record behind.")
                        .line("Let us see where you stand.")
                        .endAction(context -> LeaderboardMenu.openLeaderboardMenu(
                                context.getPlugin(),
                                context.getPlayer(),
                                1
                        ))
                        .build()
        );

        register("npc_treasuretracker",
                NpcDialogue.builder("Montgomery")
                        .defaultPitch(1.35F)
                        .lineDelayTicks(35L)
                        .line("You came at the right time ol' bean, I'm hot on a new lead!")
                        .endAction(context -> TreasureTrackerMenu.openTreasureTrackerMenu(
                                context.getPlugin(),
                                context.getPlayer()
                        ))
                        .build()
        );




        register("npc_professor",
                NpcDialogue.builder("Professor Chupopo")
                        .defaultSound(Sound.ENTITY_VILLAGER_CELEBRATE)
                        .defaultPitch(1.1F)
                        .lineDelayTicks(45L)
                        .condition(context ->
                                context.getProfile() != null
                                        && !context.getProfile().hasNpcDialogueFlag("starter_given"))
                        .line("Ah, you must be the new adventurers! I've been expecting you.")
                        .line("Allow me to introduce myself, I am Professor Chupopo, the leading Cubits researcher.")
                        .line("Oh, you haven't heard of Cubits?")
                        .line("I guess that makes sense, they've been popping up in many new regions as of late.")
                        .line("That's why I'm here, and why I called you here.")
                        .line("I'd like you to help me with my research.")
                        .line("Search for Cubits far and wide, and share your studies with me.")
                        .line("As a token of my appreciation, I'd like to gift you one of my beloved Cubits.")
                        .line("Please choose whichever one you like.")
                        .endAction(NpcDialogueActions.compound(
                                NpcDialogueActions.giveCoins(10),
                                NpcDialogueActions.markFlag("starter_given")
                        ))
                        .build()
        );

        register("npc_professor",
                NpcDialogue.builder("Professor Chupopo")
                        .defaultSound(Sound.ENTITY_VILLAGER_CELEBRATE)
                        .defaultPitch(1.1F)
                        .lineDelayTicks(45L)
                        .line("There are many new kinds of Cubits being discovered day by day.")
                        .line("It truly is exciting times that we are living in!")
                        .line("I will have more research tasks for you soon, but for now, please continue your research from your Achievements log.")
                        .build()
        );





        register("npc_carrot",
                NpcDialogue.builder("Carrot")
                        //.defaultSound(Sound.ENTITY_VILLAGER_CELEBRATE)
                        .defaultPitch(1.3F)
                        .line("Heya, welcome to my shop!")
                        .line("I get new items shipped in daily, so make sure to check back often.")
                        .endAction(context -> GeneralStoreMenu.OpenTreatStore(context.getPlugin(), context.getPlayer(), "Treat Shop", SetDailyShopStock.general_store_Item1, SetDailyShopStock.general_store_Item2, SetDailyShopStock.general_store_Item3, SetDailyShopStock.general_store_Item4, SetDailyShopStock.general_store_Item5, context.getPlugin().getPlayerProfileManager().getProfileOf(context.getPlayer().getUniqueId()).getPlayerVariables().get(PlayerVariables.FAVOR_GENERALSHOP)))
                        .build()
        );

        register("npc_curiosity",
                NpcDialogue.builder("Shayde")
                        .defaultSound(Sound.ENTITY_PILLAGER_AMBIENT)
                        .defaultPitch(0.6F)
                        .line("Welcome weary traveler...")
                        .endAction(context -> CuriosityGemShop.openCuriosityGemShop(context.getPlugin(), context.getPlayer()))
                        .build()
        );

        register("npc_tugboat",
                NpcDialogue.builder("Tugboat Jones")
                        .defaultSound(Sound.ENTITY_VILLAGER_TRADE)
                        .defaultPitch(0.9F)
                        .line("Aye, catch anything good matey?")
                        //.line("I get new items shipped in daily, so make sure to check back often.")
                        .endAction(context -> FishermanMenu.openFishermanMenu(context.getPlugin(), context.getPlayer()))
                        .build()
        );

        register("npc_slayer",
                NpcDialogue.builder("Gregor")
                        .defaultSound(Sound.ENTITY_VINDICATOR_AMBIENT)
                        .defaultPitch(0.6F)
                        .line("Aye, lookin' for a slayer task?")
                        //.line("I get new items shipped in daily, so make sure to check back often.")
                        .endAction(context -> SlayerMenu.openSlayerMenu(context.getPlugin(), context.getPlayer()))
                        .build()
        );

        register("npc_sellshop",
                NpcDialogue.builder("Jayce")
                        .defaultPitch(1.1F)
                        .line("Oi, you an adventurer?")
                        .line("Me? You could call me a...collector of goods.")
                        .line("I'll buy a new selection of items from you each day, yeah?")
                        .line("You got the goods? I got the coin!")
                        .endAction(context -> SellItemStore.OpenSellItemStore(context.getPlugin(), context.getPlayer()))
                        .build()
        );

        register("npc_shinycharm",
                NpcDialogue.builder("Sully")
                        .defaultPitch(0.9F)
                        .lineDelayTicks(50L)
                        .line("You there, take a look at this marvelous gemstone.")
                        .line("These rare gems have been spotted all over the islands as of late. I've taken to calling them Shiny Charms.")
                        .line("They say Shiny Cubits are drawn to their glittering sheen. I'm determined to find as many as I can!")
                        .line("If you find one, give it a right-click to collect it!")
                        .build()
        );

        register("npc_sigil_guide",
                NpcDialogue.builder("Sigil Guide")
                        .defaultPitch(0.9F)
                        .lineDelayTicks(50L)
                        .line("Sigilstones are ancient fragments.")
                        .line("Bring one to the altar, and a Cubit may answer.")
                        .line("But choose carefully. The stone is consumed.")
                        .build()
        );


        register("npc_coin_giver",
                NpcDialogue.builder("Kind Stranger")
                        .condition(context ->
                                context.getProfile() != null
                                        && !context.getProfile().hasNpcDialogueFlag("coin_giver_rewarded"))
                        .line("You look new here.")
                        .line("Take these coins. They should help.")
                        .endAction(NpcDialogueActions.compound(
                                NpcDialogueActions.giveCoins(100),
                                NpcDialogueActions.markFlag("coin_giver_rewarded")
                        ))
                        .build()
        );

        register("npc_coin_giver",
                NpcDialogue.builder("Kind Stranger")
                        .line("Spend those coins wisely.")
                        .line("There are many Cubits still waiting to be found.")
                        .build()
        );

        register("npc_bait_master",
                NpcDialogue.builder("Bait Master")
                        .defaultPitch(1.3F)
                        .line("Every fish has a favorite snack.")
                        .line("Pick the right bait, and your luck may change.")
                        .endAction(context -> FishingBaitMenu.openFishingBaitMenu(
                                context.getPlugin(),
                                context.getPlayer(),
                                1
                        ))
                        .build()
        );

        register("npc_records",
                NpcDialogue.builder("Record Keeper")
                        .defaultSound(Sound.ENTITY_VILLAGER_CELEBRATE)
                        .line("Let us see how your journey compares.")
                        .endAction(context -> LeaderboardMenu.openLeaderboardMenu(
                                context.getPlugin(),
                                context.getPlayer(),
                                1
                        ))
                        .build()
        );

        register("npc_free_bait",
                NpcDialogue.builder("Fisher")
                        .condition(context ->
                                context.getProfile() != null
                                        && !context.getProfile().hasNpcDialogueFlag("free_bait_claimed"))
                        .line("Here, try this bait.")
                        .line("Maybe it will help you catch something rare.")
                        .endAction(NpcDialogueActions.compound(
                                NpcDialogueActions.giveItem(ItemBase.BAIT_TROPICAL, 3),
                                NpcDialogueActions.markFlag("free_bait_claimed")
                        ))
                        .build()
        );







    }
}