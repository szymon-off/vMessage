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
import off.szymon.fishy.api.messenger.parser.PlaceholderParserBuilder

// What a PlayerMetaIntegration knows about one player
interface PlayerMeta {

    val prefix: String?
    val suffix: String?

    fun getValue(key: String): String?

}

// An integration that knows a player's prefix, suffix and custom metas ($prefix$, $suffix$ and &name&).
// Implementations only say what the values are, how they are written in a format (see PlaceholderScope) is handled here.
// customMeta maps the name used in formats to the meta key
abstract class PlayerMetaIntegration(id: String, pluginId: String, private val customMeta: Map<String, String>) : Integration(id, pluginId) {

    protected abstract fun getMeta(player: Player): PlayerMeta

    override fun parse(string: String, player: Player, scope: PlaceholderScope): String {
        val meta = getMeta(player)

        val builder = PlaceholderParserBuilder()
        builder.addPlaceholder(scope.dollar("prefix"), meta.prefix ?: "")
        builder.addPlaceholder(scope.dollar("suffix"), meta.suffix ?: "")

        customMeta.forEach { (name, metaKey) ->
            builder.addPlaceholder(scope.ampersand(name), meta.getValue(metaKey) ?: "")
        }

        return builder.build().parse(string)
    }

}

// Takes the place of LuckPerms when it isn't loaded, so that formats don't show $prefix$ and the like as text
class EmptyMetaIntegration(customMeta: Map<String, String>) : PlayerMetaIntegration("empty-meta", "", customMeta) {

    private val noMeta = object : PlayerMeta {
        override val prefix: String? = null
        override val suffix: String? = null
        override fun getValue(key: String): String? = null
    }

    override fun getMeta(player: Player): PlayerMeta = noMeta

}
