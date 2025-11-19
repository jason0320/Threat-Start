package data.threatstart.scripts.rulecmd

import com.fs.starfarer.api.campaign.CampaignFleetAPI
import com.fs.starfarer.api.campaign.InteractionDialogAPI
import com.fs.starfarer.api.campaign.rules.MemoryAPI
import com.fs.starfarer.api.combat.ShipHullSpecAPI
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin
import com.fs.starfarer.api.util.Misc

class ts_getFabricator: BaseCommandPlugin() {
    override fun execute(ruleId: String?, dialog: InteractionDialogAPI?, params: MutableList<Misc.Token>?, memoryMap: MutableMap<String, MemoryAPI>?): Boolean {
        val memory = getEntityMemory(memoryMap)
        val type = params!![0].getInt(memoryMap)
        when (type){
            1 -> {
                val target = dialog?.interactionTarget
                if (target !is CampaignFleetAPI) {
                    return false
                }
                val fleet: CampaignFleetAPI = target

                var hasFabricator = false

                for (member in fleet.fleetData.membersListCopy) {
                    val variant = member.variant
                    val hullSpec: ShipHullSpecAPI? = variant?.hullSpec
                    val baseHull = hullSpec?.baseHullId

                    if (baseHull == "fabricator_unit") {
                        hasFabricator = true
                        break
                    }
                }
                return hasFabricator
            }
        }


        return false
    }
}