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

package off.szymon.vmessage.message.handler

import com.velocitypowered.api.event.EventTask
import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.connection.DisconnectEvent
import com.velocitypowered.api.network.ProtocolState
import com.velocitypowered.api.proxy.Player
import off.szymon.vmessage.config.Config
import off.szymon.vmessage.message.ConnectionHandler
import off.szymon.vmessage.message.ServerAliases

class LeaveHandler : ConnectionHandler("leave") {

    private val serverAliases = ServerAliases.get()

    @Subscribe
    fun onLeave(event: DisconnectEvent): EventTask? {
        // never reached a server, so no join message was sent either.
        // the login status isn't enough, because it's also different for players kicked by a backend
        if (event.loginStatus != DisconnectEvent.LoginStatus.SUCCESSFUL_LOGIN && event.player.protocolState != ProtocolState.PLAY) return null

        if (event.player.hasPermission(Config.get().tree.settings.silentPermissions.leave)) return null
        return EventTask.async { broadcast(event.player) }
    }

    override fun getPlaceholders(player: Player): Map<String, String> = mapOf(
        $$"$player$" to player.username,
        $$"$server$" to serverAliases.getServerName(player.currentServer)
    )

}
