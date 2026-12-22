package name.modid.clientServersideApi.example

import name.modid.clientServersideApi.Client
import name.modid.clientServersideApi.ClientResponsePayloadMC
import name.modid.clientServersideApi.FriendlyPacketBuilder
import org.bukkit.Location
import org.bukkit.Server
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin

class MultiClientResponseExample constructor(val server: Server, val plugin: JavaPlugin, val clientSet: MutableMap<Player, Client>): TestInit {
    override fun init() {
        val data: MutableMap<ClientResponsePayloadMC, Runnable> = mutableMapOf()
        var id = 112
        val interId = 100




        //  Meta 2 is call interact
        data[ClientResponsePayloadMC(interId, 2,0,0,0)] = Runnable {
            server.onlinePlayers.forEach {
                it.sendPluginMessage(plugin,
                    "reliquary:message_payload",
                    FriendlyPacketBuilder.createMessagePayload(
                        16f,
                        13f,
                        10f,
                        275f,
                        "Интеракция",
                        "Игрок чёто жмякнул",
                        false,
                        0).toByteArray())
            }
        }


        server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:message_payload")
        server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:interact_payload")


        //  See the structure:
        //      Int: id
        //      Byte: meta
        //      Byte: additional meta first
        //      Byte: additional meta second
        //      Byte: additional meta third
        //
        //  The main payload for event bus. Cache the id, check meta and all additional's meta and run you logic! Client send this after every event with interaction.
        //  Meta map:
        //      0 - reject interaction message
        //          Additional meta first:
        //          0 - if basic reject
        //          1 - if timeout
        //      1 - accept interaction message
        //      2 - calling interact event
        server.messenger.registerIncomingPluginChannel(plugin, "reliquary:client_response", { _, plr, payload ->

            //
            //  Use FriendlyPacketBuilder for build server response or read client payload. It used correct impl of the Utf8 and it is safe
            //
            val foo = FriendlyPacketBuilder.parseClientResponsePayload(payload)
            if (foo != null) {
                data[foo]?.run()
                return@registerIncomingPluginChannel
            }

            //  Not valid payload
        })


        server.scheduler.runTaskLater(plugin, Runnable {
            server.onlinePlayers.forEach {
                it.sendPluginMessage(plugin,
                    "reliquary:message_payload",
                    FriendlyPacketBuilder.createMessagePayload(
                        16f,
                        13f,
                        115f,
                        275f,
                        "Проигнорируй",
                        "",
                        true,
                        id).toByteArray()
                )
            }

            //  Meta additional first 1 is ignored
            data[ClientResponsePayloadMC(id, 0,1,0,0)] = Runnable {
                server.onlinePlayers.forEach {
                    it.sendPluginMessage(plugin,
                        "reliquary:message_payload",
                        FriendlyPacketBuilder.createMessagePayload(
                            16f,
                            13f,
                            115f,
                            275f,
                            "Проигнорировано",
                            "Игрок прогнорировал",
                            false,
                            0).toByteArray())
                }
            }
        }, 100L)

        server.scheduler.runTaskLater(plugin, Runnable {
            server.onlinePlayers.forEach {
                id++
                it.sendPluginMessage(plugin,
                    "reliquary:message_payload",
                    FriendlyPacketBuilder.createMessagePayload(
                        16f,
                        13f,
                        115f,
                        275f,
                        "Отклони",
                        "",
                        true,
                        id).toByteArray()
                )
                //  Meta 0 is reject
                data[ClientResponsePayloadMC(id, 0,0,0,0)] = Runnable {
                    server.onlinePlayers.forEach {
                        it.sendPluginMessage(plugin,
                            "reliquary:message_payload",
                            FriendlyPacketBuilder.createMessagePayload(
                                16f,
                                13f,
                                115f,
                                275f,
                                "Отклонено",
                                "Игрок отклонил",
                                false,
                                0).toByteArray())
                    }
                }



                id++
                it.sendPluginMessage(plugin,
                    "reliquary:message_payload",
                    FriendlyPacketBuilder.createMessagePayload(
                        16f,
                        13f,
                        115f,
                        275f,
                        "Прими",
                        "",
                        true,
                        id).toByteArray()
                )

                //  Meta 1 is accept
                data[ClientResponsePayloadMC(id, 1,0,0,0)] = Runnable {
                    server.onlinePlayers.forEach {
                        it.sendPluginMessage(plugin,
                            "reliquary:message_payload",
                            FriendlyPacketBuilder.createMessagePayload(
                                16f,
                                13f,
                                115f,
                                275f,
                                "Принято",
                                "Игрок принял",
                                false,
                                0).toByteArray())
                    }
                }
            }
        }, 220L)


        server.scheduler.runTaskTimer(plugin, Runnable {
            server.onlinePlayers.forEach {
                if (it.location.distance(Location(server.worlds[0], -19.0,108.0, -5.0)) < 5) {
                    it.sendPluginMessage(plugin,
                        "reliquary:interact_payload",
                        FriendlyPacketBuilder.createInteractionPayload(
                            "Взаимодействовать",
                            interId,
                            false).toByteArray()
                    )
                } else {
                    it.sendPluginMessage(plugin,
                        "reliquary:interact_payload",
                        FriendlyPacketBuilder.createInteractionPayload(
                            "",
                            interId,
                            true).toByteArray()
                    )
                }
            }
        }, 1L, 20L)
    }
}