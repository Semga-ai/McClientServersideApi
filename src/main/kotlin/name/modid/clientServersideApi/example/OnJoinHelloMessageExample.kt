package name.modid.clientServersideApi.example


import name.modid.clientServersideApi.Client
import name.modid.clientServersideApi.FriendlyPacketBuilder
import org.bukkit.Server
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin

class OnJoinHelloMessageExample constructor(val server: Server, val plugin: JavaPlugin, val clientSet: MutableMap<Player, Client>): TestInit {
    private val nameSize: Float = 19f
    private val descSize: Float = 15f
    private val minHeight: Float = 125f
    private val maxWidth: Float = 275f


    override fun init() {


        //
        //  Server side
        //  Структура:
        //      Float: Name text size
        //      Float: Description text size
        //      Float: Min banner height
        //      Float: Max banner width
        //      Utf8: Name text
        //      Utf8: Description text
        //      Bool: Is has response
        //      Int: Id
        //
        //  Важно!
        //      Все типы, где используется формат Utf8 для кодирования применяйти ByteArrayDataOutput.writeCurrentString(value: String) а не обычный writeString.
        //      Формат Utf8 требует запись длины строки в виде LEB128, что используется только в моей реализации записи с помощью ByteArrayDataOutput.writeLeb128Integer.
        //      С.м Extensions.kt
        //
        //  Сообщение уничтожается после 10_000 мс. Если Is has response == false вы можете подставлять любой айди, я рекомендую нулевой
        //
        server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:message_payload")


        //
        //  [ Client side ]
        //  Содержит только версию клиента в формате Integer
        //
        server.messenger.registerIncomingPluginChannel(plugin, "reliquary:client_hello_payload", {_, plr, payload ->


            //
            //  Используйте FriendlyPacketBuilder для валидации, парсинга, сборки пакетов. Он безопасен и содержит все рекомендации
            //
            val foo = FriendlyPacketBuilder.validateClientHelloPayload(payload)
            if (foo) {
                //
                //  Используйте FriendlyPacketBuilder для валидации, парсинга, сборки пакетов. Он безопасен и содержит все рекомендации
                //
                val messagePayload = FriendlyPacketBuilder.createMessagePayload(
                    nameSize,
                    descSize,
                    minHeight,
                    maxWidth,
                    "Привет ${plr.name}!!",
                    "Игроков с этим модом всё столько же, ты один, ебень... :3",
                    false,
                    0 //  Для виджетов без интераций вы можете использовать случайный или повторяющийся айди. Я рекомендую нулевой
                ).toByteArray()

                server.scheduler.runTaskLater(plugin, Runnable {
                    plr.sendPluginMessage(plugin, "reliquary:message_payload", messagePayload)
                }, 55L)
            }
        })
    }
}