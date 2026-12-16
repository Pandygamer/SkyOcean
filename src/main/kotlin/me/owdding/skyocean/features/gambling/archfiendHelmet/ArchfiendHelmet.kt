package me.owdding.skyocean.features.gambling.archfiendHelmet

import me.owdding.lib.utils.strings.StringGroup.Companion.resolve
import me.owdding.skyocean.config.features.gambling.GamblingConfig
import me.owdding.skyocean.events.RegisterSkyOceanCommandEvent
import me.owdding.skyocean.utils.LateInitModule
import me.owdding.skyocean.utils.RemoteStrings
import me.owdding.skyocean.utils.Utils
import tech.thatgravyboat.skyblockapi.api.SkyBlockAPI
import tech.thatgravyboat.skyblockapi.api.datatype.DataTypes
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.chat.ChatReceivedEvent
import tech.thatgravyboat.skyblockapi.api.item.calculator.getItemValue
import tech.thatgravyboat.skyblockapi.api.remote.api.SkyBlockId
import tech.thatgravyboat.skyblockapi.utils.extentions.toIntValue
import tech.thatgravyboat.skyblockapi.utils.regex.RegexUtils.match

@LateInitModule
object ArchfiendHelmet {

    private val group = RemoteStrings.resolve()
    private val doubleRegex by group.regex("JACKPOT! You just DOUBLED an? (?<item>.+?)(?: x(?<amount>\\d+))?!")
    private val deleteRegex by group.regex("WOMP WOMP! You just DELETED an? (?<item>.+?)(?: x(?<amount>\\d+))?!")
    private var doubledAmount = 0 //TODO write to file
    private var deletedAmount = 0 //TODO write to file
    private var profit: Long = 0

    @Subscription
    private fun onMessage(event: ChatReceivedEvent.Pre) {
        if (!GamblingConfig.archfiendDoubleNothing) return
        when {
            doubleRegex.match(event.text) -> doubleRegex.match(event.text) { match->
                ++doubledAmount
                val id = SkyBlockId.fromName(match["item"] ?: return@match, dropLast = false) ?: return@match
                val count = match["amount"].toIntValue().coerceAtLeast(1)
                val totalValue = id.toItem().getItemValue().price * count
                profit += totalValue
            }
            deleteRegex.match(event.text) -> deleteRegex.match(event.text) { match->
                ++deletedAmount
                val id = SkyBlockId.fromName(match["item"] ?: return@match, dropLast = false) ?: return@match
                val count = match["amount"].toIntValue().coerceAtLeast(1)
                val totalValue = id.toItem().getItemValue().price * count
                profit -= totalValue
            }
        }
    }
}
