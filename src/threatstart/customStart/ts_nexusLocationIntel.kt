package data.threatstart.customStart

import com.fs.starfarer.api.Global
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin
import com.fs.starfarer.api.impl.campaign.ids.Tags
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin
import com.fs.starfarer.api.impl.campaign.procgen.themes.MiscellaneousThemeGenerator
import com.fs.starfarer.api.ui.SectorMapAPI
import com.fs.starfarer.api.ui.TooltipMakerAPI
import com.fs.starfarer.api.util.IntervalUtil
import lunalib.lunaExtensions.getSystemsWithTag

class ts_nexusLocationIntel: BaseIntelPlugin() {
    val sprite = Global.getSettings().getSpriteName("icons", "threatflag")
    val check = IntervalUtil(1f,1f)

    override fun createSmallDescription(info: TooltipMakerAPI?, width: Float, height: Float) {
        info!!.addImage(sprite, width,5f)
        info.addPara("You are privy to the location of any Fabricator Unit in the sector, owing to your background.", 5f)
        info.addPara("The following systems contain a Fabricator Unit;", 10f)

        val nexii = Global.getSector().getSystemsWithTag(Tags.SYSTEM_CAN_SPAWN_THREAT)
        nexii.forEach {
            if (it.isInConstellation) {
                if (it.constellation.name.startsWith("The")){
                    info.addPara("${it.name}, in ${it.constellation.name}", 10f).setHighlight(it.name)

                } else {
                    info.addPara("${it.name}, in the ${it.constellation.name}", 10f).setHighlight(it.name)

                }
            }
            else {
                info.addPara("${it.name}", 10f).setHighlight(it.name)
            }
        }

        info.addPara("You may repair and restock at any Fabricator Unit by docking and opening a comm link.", 5f)
    }

    override fun getIcon(): String {
        return sprite
    }

    override fun advanceImpl(amount: Float) {

            if (!Global.getSector().intelManager.hasIntelOfClass(ts_nexusHostilityIntel::class.java) && Global.getSector().playerFleet.fleetPoints >= 200) {
                Global.getSector().intelManager.addIntel(ts_nexusHostilityIntel(), false)
            }
            else if (Global.getSector().intelManager.hasIntelOfClass(ts_nexusHostilityIntel::class.java) && !Global.getSector().hasTransientScript(ts_nexusHostilityIntel::class.java)){
                Global.getSector().addTransientScript(ts_nexusHostilityIntel())
            }

    }

    override fun isHidden(): Boolean {
        return false
    }
    override fun autoAddCampaignMessage(): Boolean {
        return true
    }

    override fun getCommMessageSound(): String {
        return getSoundMajorPosting()
    }
    override fun getListInfoParam(): Any {
        return IntelInfoPlugin.ListInfoMode.MESSAGES
    }


    override fun isImportant(): Boolean {
        return true
    }

    override fun shouldRemoveIntel(): Boolean {
        return false
    }

    override fun getSortTier(): IntelInfoPlugin.IntelSortTier {
        return IntelInfoPlugin.IntelSortTier.TIER_1
    }

    override fun getIntelTags(map: SectorMapAPI?): Set<String>? {
        val tags = super.getIntelTags(map)
        tags.add(Tags.INTEL_IMPORTANT)
        return tags
    }


    override fun getName(): String {
        return "Threat Network"
    }

}