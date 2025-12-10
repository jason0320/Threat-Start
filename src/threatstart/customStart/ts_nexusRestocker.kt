package data.threatstart.customStart

import com.fs.starfarer.api.Global
import com.fs.starfarer.api.campaign.LocationAPI
import com.fs.starfarer.api.campaign.listeners.EconomyTickListener
import com.fs.starfarer.api.impl.campaign.ids.Factions
import com.fs.starfarer.api.impl.campaign.ids.MemFlags

class ts_nexusRestocker : EconomyTickListener { // restocks nexii monthly
    override fun reportEconomyTick(iterIndex: Int) {
    }

    override fun reportEconomyMonthEnd() {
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

                        for (member in fleet.fleetData.membersListCopy) {
                            val baseHull = member.variant?.hullSpec?.baseHullId
                            if (baseHull == "fabricator_unit") {
                                hasFab = true
                            }
                        }
                    }
                    if (hasFab) {
                        if (fleet.cargo != null) {
                            fleet.cargo.clear()
                        }
                        fleet.cargo.addAll(addNexusCargo(fleet))
                    }
                }
            }
        }
    }
}