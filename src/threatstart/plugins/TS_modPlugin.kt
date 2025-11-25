package data.threatstart.plugins

import com.fs.starfarer.api.BaseModPlugin
import com.fs.starfarer.api.EveryFrameScript
import com.fs.starfarer.api.Global
import com.fs.starfarer.api.campaign.GenericPluginManagerAPI
import com.fs.starfarer.api.campaign.LocationAPI
import com.fs.starfarer.api.combat.ShipAPI
import com.fs.starfarer.api.combat.ShipHullSpecAPI
import com.fs.starfarer.api.impl.campaign.ids.Factions
import com.fs.starfarer.api.impl.campaign.ids.Commodities
import com.fs.starfarer.api.impl.campaign.ids.Conditions
import com.fs.starfarer.api.impl.campaign.ids.MemFlags
import data.threatstart.customStart.addNexusCargo
import data.threatstart.customStart.ts_nexusRestocker
import exerelin.campaign.DiplomacyManager
import kaysaar.aotd_question_of_loyalty.data.scripts.commision.AoTDCommissionDataManager
import lunalib.lunaSettings.LunaSettings

class TS_modPlugin: BaseModPlugin() {

    override fun onGameLoad(newGame: Boolean) { // the mod plugin is TA but most things are labelled SB because i refactored wayyy too fucking late kill me
        val plugins: GenericPluginManagerAPI = Global.getSector().genericPlugins
        val sector = Global.getSector()
        val intmgr = Global.getSector().intelManager
        // if (!plugins.hasPlugin(ts_campaignPlugin::class.java)) plugins.addPlugin(ts_campaignPlugin())
        Global.getSector().registerPlugin(ts_campaignPlugin())

        if ( Global.getSector().memoryWithoutUpdate.getBoolean("\$ts_nexusStart")){
            val variants = Global.getSettings().allVariantIds
            Global.getSector().getFaction(Factions.THREAT).knownShips.forEach {

                if (Global.getSettings().getHullSpec(it).manufacturer != "Threat" && it != "rat_genesis") { // vague attempt to force remnants to re-learn hulls on save load if they don't have a default role
                    var role = "combatSmall" // we had to blacklist genesis because it uses a boss script that makes the game shit itself, i think?
                    when (Global.getSettings().getHullSpec(it).hullSize) {
                        ShipAPI.HullSize.CAPITAL_SHIP -> role = "combatCapital"
                        ShipAPI.HullSize.CRUISER -> role = "combatLarge"
                        ShipAPI.HullSize.DESTROYER -> role = "combatMedium"
                        else -> role = "combatSmall"
                    }
                    for (variant in variants) {
                        //if (Global.getSettings().getVariant(variant).hullSpec.hullId == it && Global.getSettings().getVariant(variant).isGoalVariant) {
                        if (Global.getSettings().getVariant(variant).hullSpec.hullId == it && Global.getSettings().getVariant(variant).isGoalVariant) {
                            Global.getSettings().addDefaultEntryForRole(role, variant, 0f) // set 0 weight so it doesn't bleed over into other fleets (if we learned the eternity and set it to >0 weight, it would spawn in enigma fleets. this is bad!)
                            Global.getSettings().addEntryForRole(Factions.THREAT, role, variant, (0.5f)) // 1 weight is actually pretty high
                        }
                    }
                }
            }

            if (!Global.getSector().listenerManager.hasListenerOfClass(ts_nexusRestocker::class.java))
            {
                Global.getSector().listenerManager.addListener(ts_nexusRestocker())
            }

            if (newGame){
                sector.addScript(ts_threatFleetTamerScript())

                val player = Global.getSector().getFaction(Factions.PLAYER)
                val remmy = Global.getSector().getFaction(Factions.THREAT)
                var peacefulMode = LunaSettings.getBoolean("zz threatstart", "peacefulMode")!!
                for (faction in Global.getSector().getAllFactions()) {
                    val factionId = faction.getId()
                    if (factionId == Factions.PLAYER) continue
                    if (factionId == Factions.DERELICT) continue
                    if (factionId == "nex_derelict") continue
                    if (factionId == Factions.THREAT) continue
                    if (factionId == Factions.OMEGA) continue
                    if (factionId == Factions.TRITACHYON) continue
                    if (factionId == "sotf_dustkeepers") continue
                    if (factionId == "sotf_dustkeepets_proxies") continue
                    if (factionId == "sotf_sierra_faction") continue
                    if (factionId == "sotf_dreaminggestalt") continue

                    if (peacefulMode) {
                        remmy.setRelationship(factionId, 0f)
                        remmy.setRelationship(Factions.TRITACHYON, 0f)
                        remmy.setRelationship(Factions.PIRATES, DiplomacyManager.STARTING_RELATIONSHIP_HOSTILE)
                        player.setRelationship(Factions.PIRATES, DiplomacyManager.STARTING_RELATIONSHIP_HOSTILE)
                        remmy.setRelationship(Factions.LUDDIC_PATH, DiplomacyManager.STARTING_RELATIONSHIP_HOSTILE)
                        player.setRelationship(Factions.LUDDIC_PATH, DiplomacyManager.STARTING_RELATIONSHIP_HOSTILE)
                        remmy.setRelationship(Factions.LUDDIC_CHURCH, DiplomacyManager.STARTING_RELATIONSHIP_HOSTILE)
                        player.setRelationship(Factions.LUDDIC_CHURCH, DiplomacyManager.STARTING_RELATIONSHIP_HOSTILE)
                    }
                    else
                    {
                        player.setRelationship(factionId, DiplomacyManager.STARTING_RELATIONSHIP_HOSTILE)
                        remmy.setRelationship(factionId, DiplomacyManager.STARTING_RELATIONSHIP_HOSTILE)
                    }
                }

                Global.getSector().getFaction(Factions.PLAYER).setRelationship(Factions.DERELICT, 0f)
                Global.getSector().getFaction(Factions.PLAYER).setRelationship(Factions.REMNANTS, 0f)
                Global.getSector().getFaction(Factions.THREAT).setRelationship(Factions.DERELICT, 0f)
                Global.getSector().getFaction(Factions.THREAT).setRelationship(Factions.REMNANTS, 0f)

                if (Global.getSettings().modManager.isModEnabled("secretsofthefrontier")) {
                    Global.getSector().getFaction(Factions.PLAYER).setRelationship("sotf_dustkeepers", 0f)
                    Global.getSector().getFaction(Factions.PLAYER).setRelationship("sotf_dustkeepets_proxies", 0f)
                    Global.getSector().getFaction(Factions.PLAYER).setRelationship("sotf_sierra_faction", 0f)
                    Global.getSector().getFaction(Factions.PLAYER).setRelationship("sotf_dreaminggestalt", 0f)
                    Global.getSector().getFaction(Factions.THREAT).setRelationship("sotf_dustkeepers", 0f)
                    Global.getSector().getFaction(Factions.THREAT).setRelationship("sotf_dustkeepets_proxies", 0f)
                    Global.getSector().getFaction(Factions.THREAT).setRelationship("sotf_sierra_faction", 0f)
                    Global.getSector().getFaction(Factions.THREAT).setRelationship("sotf_dreaminggestalt", 0f)
                }

                Global.getSector().playerFleet.fleetData.membersListCopy.forEach {
                    it.repairTracker.cr = 1f
                    it.status.hullFraction = 1f
                }
            }

            if (Global.getSettings().modManager.isModEnabled("IndEvo")) {
                Global.getSector().getFaction(Factions.PLAYER).setRelationship("IndEvo_derelict", 0f)
                Global.getSector().getFaction(Factions.THREAT).setRelationship("IndEvo_derelict", 0f)
            }

            if (Global.getSettings().modManager.isModEnabled("aotd_qol")) {
                val market = Global.getSector().economy.getMarket("ts_nexusMarket")
                if (market != null){
                    if (market.hasCondition(Conditions.DECIVILIZED_SUBPOP)){
                        market.removeCondition(Conditions.DECIVILIZED_SUBPOP)
                    }
                    if (market.hasCondition(Conditions.DECIVILIZED)){
                        market.removeCondition(Conditions.DECIVILIZED)
                    }
                    if (market.hasCondition(Conditions.RECENT_UNREST)){
                        market.removeCondition(Conditions.RECENT_UNREST)
                    }
                    for (i in 2..10) {
                        val condId = "population_$i"
                        if (market.hasCondition(condId)) {
                            market.removeCondition(condId)
                            market.addCondition(Conditions.POPULATION_1)
                        }
                    }
                    if (market.size != 1) {
                        market.size = 1
                    }
                    if (market.getCommodityData(Commodities.SUPPLIES).available < 1500) {
                        market.getCommodityData(Commodities.SUPPLIES).addTradeMod(Factions.THREAT, 1500f, 30f)
                    }
                    if (market.getCommodityData(Commodities.FOOD).available < 5000) {
                        market.getCommodityData(Commodities.FOOD).addTradeMod(Factions.THREAT, 5000f, 30f)
                    }
                }

                val manager = AoTDCommissionDataManager.getInstance()
                val rankIds = listOf(
                    "mercenary",
                    "auxiliary",
                    "commander",
                    "admiral",
                    "planetary_governor",
                    "system_governor",
                    "grand_moff"
                )

                for (id in rankIds) {
                    val old = manager.getRank(id)
                    if (old != null) {
                        val tags = old.tags.toMutableSet()
                        if (!tags.contains("nonrestrictive_colonization")) {
                            tags.add("nonrestrictive_colonization")
                            old.tags = tags
                        }
                        old.tags = tags
                        manager.addRank(old)
                    }
                }
            }

            val remmy = Global.getSector().getFaction(Factions.THREAT)
            remmy.isShowInIntelTab = true
        }
    }

    class ts_threatFleetTamerScript : EveryFrameScript {

        override fun isDone(): Boolean = false
        override fun runWhilePaused(): Boolean = true

        override fun advance(amount: Float) {

            if (Global.getSector().memoryWithoutUpdate.getBoolean("\$ts_nexusStart")) {
                val sector = Global.getSector()!!
                val locs = mutableListOf<LocationAPI>()
                locs += sector.hyperspace
                locs += sector.starSystems

                for (loc in locs) {
                    for (fleet in loc.fleets) {
                        if (fleet.faction?.id == Factions.THREAT) {
                            val mem = fleet.memoryWithoutUpdate
                            var hasFab = false
                            if (mem.get(MemFlags.MEMORY_KEY_MAKE_HOSTILE) != null) {

                                mem.unset(MemFlags.FLEET_INTERACTION_DIALOG_CONFIG_OVERRIDE_GEN)
                                mem.unset(MemFlags.MEMORY_KEY_MAKE_AGGRESSIVE)
                                mem.unset(MemFlags.MEMORY_KEY_MAKE_HOSTILE)
                                mem.unset(MemFlags.MEMORY_KEY_ALLOW_LONG_PURSUIT)

                                for (member in fleet.fleetData.membersListCopy) {
                                    val baseHull = member.variant?.hullSpec?.baseHullId
                                    if (baseHull == "fabricator_unit") {
                                        hasFab = true
                                    }
                                }

                                if (hasFab) {
                                    if (fleet.cargo.supplies < 2999f) {
                                        fleet.cargo.addAll(addNexusCargo(fleet))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}