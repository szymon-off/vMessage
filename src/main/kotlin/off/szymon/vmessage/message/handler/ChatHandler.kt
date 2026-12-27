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
import com.velocitypowered.api.event.PostOrder
import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.player.PlayerChatEvent
import com.velocitypowered.api.proxy.Player
import off.szymon.vmessage.VMessage
import off.szymon.vmessage.config.Config
import off.szymon.vmessage.message.MessageSanitizer
import off.szymon.vmessage.message.MessagesHandler
import off.szymon.vmessage.message.parser.ChatParser

class ChatHandler : MessagesHandler("chat") {

    override val requiresMessage: Boolean = true

    private val order: PostOrder = try {
        PostOrder.valueOf(Config.get().tree.messages.chat.order.uppercase())
    } catch (e: IllegalArgumentException) {
        VMessage.get().logger.warn("Invalid order value in config for chat messages: ${Config.get().tree.messages.chat.order}. Defaulting to LAST.")
        PostOrder.LAST
    }

    fun onChat(event: PlayerChatEvent): EventTask? {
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

    // I had to do it this way because annotation args must be compile-time static

    @Subscribe(order = PostOrder.FIRST)
    fun onChatFirst(event: PlayerChatEvent): EventTask? = if (order == PostOrder.FIRST) onChat(event) else null

    @Subscribe(order = PostOrder.EARLY)
    fun onChatEarly(event: PlayerChatEvent): EventTask? = if (order == PostOrder.EARLY) onChat(event) else null

    @Subscribe(order = PostOrder.NORMAL)
    fun onChatNormal(event: PlayerChatEvent): EventTask? = if (order == PostOrder.NORMAL) onChat(event) else null

    @Subscribe(order = PostOrder.LATE)
    fun onChatLate(event: PlayerChatEvent): EventTask? = if (order == PostOrder.LATE) onChat(event) else null

    @Subscribe(order = PostOrder.LAST)
    fun onChatLast(event: PlayerChatEvent): EventTask? = if (order == PostOrder.LAST) onChat(event) else null

}