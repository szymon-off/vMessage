/*
 * vMessage
 * Copyright (c) 2026.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * See the LICENSE file in the project root for details.
 */

package off.szymon.vmessage.integration

import com.velocitypowered.api.proxy.Player
import net.luckperms.api.LuckPermsProvider
import off.szymon.vmessage.config.Config

class LuckPermsIntegration : PlayerMetaIntegration("luck-perms", "luckperms", Config.get().tree.placeholders.luckPerms.customMeta) {

    val api = LuckPermsProvider.get()
    val playerAdapter = api.getPlayerAdapter(Player::class.java)

    override fun getMeta(player: Player): PlayerMeta {
        val metaData = playerAdapter.getMetaData(player)

        return object : PlayerMeta {
            override val prefix: String? = metaData.prefix
            override val suffix: String? = metaData.suffix
            override fun getValue(key: String): String? = metaData.getMetaValue(key)
        }
    }

}
