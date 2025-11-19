package data.threatstart.plugins

import com.fs.starfarer.api.PluginPick
import com.fs.starfarer.api.campaign.*
import com.fs.starfarer.api.campaign.CampaignPlugin.PickPriority

class ts_campaignPlugin: BaseCampaignPlugin() {

    override fun pickAICoreOfficerPlugin(commodityId: String): PluginPick<AICoreOfficerPlugin>? {
        return when (commodityId) {
            "ts_playercore" -> PluginPick<AICoreOfficerPlugin>(ts_coreThingyPlugin(), PickPriority.MOD_SET)
            else -> null
        }
    }




}