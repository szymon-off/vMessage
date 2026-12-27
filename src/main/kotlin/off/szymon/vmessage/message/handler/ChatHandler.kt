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

import com.velocitypowered.api.event.AwaitingEventExecutor
import com.velocitypowered.api.event.EventTask
import com.velocitypowered.api.event.PostOrder
import com.velocitypowered.api.event.player.PlayerChatEvent
import com.velocitypowered.api.proxy.Player
import off.szymon.vmessage.VMessage
import off.szymon.vmessage.config.Config
import off.szymon.vmessage.message.MessageSanitizer
import off.szymon.vmessage.message.MessagesHandler
import off.szymon.vmessage.message.parser.ChatParser

class ChatHandler : MessagesHandler("chat"), AwaitingEventExecutor<PlayerChatEvent> {

    override val requiresMessage: Boolean = true

    // CUSTOM is a PostOrder too, but it isn't an actual position
    @Suppress("DEPRECATION")
    private val order: PostOrder = PostOrder.entries
        .find { it != PostOrder.CUSTOM && it.name == Config.get().tree.messages.chat.order.uppercase() }
        ?: run {
            VMessage.get().logger.warn("Invalid order value in config for chat messages: ${Config.get().tree.messages.chat.order}. Defaulting to LAST.")
            PostOrder.LAST
        }

    // not a @Subscribe method like the other handlers, because annotation args must be compile-time static and order is from the config
    @Suppress("DEPRECATION")
    override fun register() {
        VMessage.get().proxy.eventManager.register(VMessage.get(), PlayerChatEvent::class.java, order, this)
    }

    override fun executeAsync(event: PlayerChatEvent): EventTask? {
        // If other plugins canceled (like LibertyBans or LiteBans if the player is muted)
        if (!event.result.isAllowed) return null

        return EventTask.async {
            // before denying, so that if this throws the message still reaches the backend instead of vanishing
            broadcast(event.player, event.message)

            // a player that is switching servers has no server for SignedVelocity to tell about the cancel,
            // and denying a signed message while it can't makes Velocity kick the player
            // (this check was first proposed by XenWayne in https://github.com/szymon-off/vMessage/pull/22)
            if (event.player.currentServer.isEmpty) return@async

            @Suppress("DEPRECATION")
            event.result = PlayerChatEvent.ChatResult.denied() // Possible because of Signed Velocity Dependency
        }
    }

    override fun broadcast(player: Player, message: String) {
        val chatConfig = Config.get().tree.messages.chat
        sendMessage(
            VMessage.get().proxy,
            chatConfig.format,
            ChatParser(player, MessageSanitizer.sanitize(message, chatConfig.allowMiniMessage)),
        )
    }

}
