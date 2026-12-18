package name.modid.clientServersideApi.example

import com.google.common.io.ByteStreams
import name.modid.clientServersideApi.Client
import name.modid.clientServersideApi.writeCurrentString
import org.bukkit.Server
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin

class OnJoinHelloMessageExample constructor(val server: Server, val plugin: JavaPlugin, val clientSet: MutableMap<Player, Client>): TestInit {
    private val nameSize: Float = 20f
    private val descSize: Float = 15f
    private val minHeight: Float = 125f
    private val maxWidth: Float = 275f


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
        //
        //  Attention!
        //      All types where format is "Utf8" length is coding in LEB128. You need use ByteArrayDataOutput.writeCurrentString(value: String).
        //      This impl used implementation of ByteArrayDataOutput.writeLeb128Integer for correct encode of a String
        //
        //  The banner on the client side is destroyed after 10800 millis
        //
        server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:message_payload")

        //
        //  Server side
        //  Contains only NameSpace of the Interaction event. Format is Utf8
        //
        //  Attention!
        //      All types where format is "Utf8" length is coding in LEB128. You need use ByteArrayDataOutput.writeCurrentString(value: String).
        //      This impl used implementation of ByteArrayDataOutput.writeLeb128Integer for correct encode of a String
        //
        //  The banner on the client side is destroyed ONLY after received reliquary:interact_remove_payload OR is left the game
        //
        server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:interact_payload")

        //
        //  Server side
        //  Contains only NameSpace of the Interaction event. Format is Utf8
        //
        //  Attention!
        //      All types where format is "Utf8" length is coding in LEB128. You need use ByteArrayDataOutput.writeCurrentString(value: String).
        //      This impl used implementation of ByteArrayDataOutput.writeLeb128Integer for correct encode of a String
        //
        //  Destroyed the banner on the client side by NameSpace
        //
        server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:interact_remove_payload")

        //
        //  Server side
        //  See the structure:
        //      Utf8: NameSpace (Can be empty)
        //      Utf8: Message
        //
        //  Attention!
        //      All types where format is "Utf8" length is coding in LEB128. You need use ByteArrayDataOutput.writeCurrentString(value: String).
        //      This impl used implementation of ByteArrayDataOutput.writeLeb128Integer for correct encode of a String
        //
        //  The banner on the client side is destroyed after 12000 millis
        //
        server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:dialog_payload")


        //
        //  Client side
        //  Contains only version of client mod in format Integer.
        //  You can see example code in a union type
        //
        server.messenger.registerIncomingPluginChannel(plugin, "reliquary:client_hello_payload", {_, plr, payload ->

            //  !!
            //
            //  Always check is valid format on the client side packet types
            //
            //  !!
            val foo = payload.size in 1..4
            if (foo) {
                val stream = ByteStreams.newDataInput(payload)
                val v = stream.readInt()
                clientSet[plr] = Client(v)




                val outStream = ByteStreams.newDataOutput()

                outStream.writeFloat(nameSize)
                outStream.writeFloat(descSize)
                outStream.writeFloat(minHeight)
                outStream.writeFloat(maxWidth)

                //  !!!
                //
                //  DO NOT USE outStream.writeUtf8("foo")
                //  USE THE writeCurrentString METHOD FOR ALL "Utf8" TYPE IN A STRUCTURE THE PACKET
                //
                //  !!!
                outStream.writeCurrentString("Hello ${plr.name}!")
                outStream.writeCurrentString("You version is ${v}. Be happy! \nCount players with mod is ${clientSet.size}.")



                server.scheduler.runTaskLater(plugin, Runnable {
                    plr.sendPluginMessage(plugin, "reliquary:show_message_payload", outStream.toByteArray())
                }, 20L)
            }
        })
    }
}