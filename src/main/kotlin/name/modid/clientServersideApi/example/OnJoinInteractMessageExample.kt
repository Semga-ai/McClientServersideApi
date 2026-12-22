package name.modid.clientServersideApi.example

import com.google.common.io.ByteStreams
import name.modid.clientServersideApi.Client
import name.modid.clientServersideApi.FriendlyPacketBuilder
import name.modid.clientServersideApi.writeCurrentString
import org.bukkit.Server
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin

class OnJoinInteractMessageExample constructor(val server: Server, val plugin: JavaPlugin, val clientSet: MutableMap<Player, Client>): TestInit {
    private val nameSize: Float = 16f
    private val descSize: Float = 12f
    private val minHeight: Float = 115f
    private val maxWidth: Float = 275f



    private var id = 0


    override fun init() {

        //
        //  Register packets
        //

        //
        //  Server side
        //  See the structure:
        //      Float: Name text size
        //      Float: Description text size
        //      Float: Min banner height
        //      Float: Max banner width
        //      Utf8: Name text
        //      Utf8: Description text
        //      Bool: Is has response
        //      Int: Id
        //
        //
        //  Attention!
        //      All types where format is "Utf8" length is coding in LEB128. You need use ByteArrayDataOutput.writeCurrentString(value: String).
        //      This impl used implementation of ByteArrayDataOutput.writeLeb128Integer for correct encode of a String
        //
        //  The banner on the client side is destroyed after 10000 millis
        //
        server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:message_payload")


        //
        //  Client side
        //  Contains only version of client mod in format Integer.
        //  You can see example code in a union type
        //
        server.messenger.registerIncomingPluginChannel(plugin, "reliquary:client_hello_payload", {_, plr, payload ->

            //
            //  Use FriendlyPacketBuilder for build server response or read client payload. It used correct impl of the Utf8 and it is safe
            //
            val foo = FriendlyPacketBuilder.parseClientHelloPayload(payload)
            if (foo != null) {
                clientSet[plr] = Client(foo.id)


                //
                //  Use FriendlyPacketBuilder for build server response or read client payload. It used correct impl of the Utf8 and it is safe
                //
                val messagePayload = FriendlyPacketBuilder.createMessagePayload(
                    nameSize,
                    descSize,
                    minHeight,
                    maxWidth,
                    "Привет!",
                    "Это интерактивное уведомление.",
                    true,
                    id
                ).toByteArray()
                //
                //  Вы можете отправлять множеству клиентов виджеты с одинаковым айди, но проследите что-бы если эти виджеты интерактивны
                //  у игроков не случались ситуации когда они имеют одинаковый айди и вы не сможете разлечить их между собой.
                //  Поэтому я использовал инкремент в поле id
                //
                id += 1



                server.scheduler.runTaskLater(plugin, Runnable {
                    plr.sendPluginMessage(plugin, "reliquary:message_payload", messagePayload)
                }, 55L)
            }
        })
    }
}