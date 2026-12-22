package name.modid.clientServersideApi.example

import com.google.common.io.ByteStreams
import name.modid.clientServersideApi.Client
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




                var outStream = ByteStreams.newDataOutput()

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
                outStream.writeCurrentString("Привет!")
                outStream.writeCurrentString("Это интерактивное уведомление.")

                outStream.writeBoolean(true)
                outStream.writeInt(id)
                id += 1



                server.scheduler.runTaskLater(plugin, Runnable {
                    plr.sendPluginMessage(plugin, "reliquary:message_payload", outStream.toByteArray())
                }, 55L)
            }
        })
    }
}