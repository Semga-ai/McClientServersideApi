package name.modid.clientServersideApi

import name.modid.clientServersideApi.example.OnJoinHelloMessageExample
import name.modid.clientServersideApi.example.TestInit
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin

//
//------------------------------------------------------|
//                                                      |
//                                                      |
//               >>  All payload types <<               |
//                                                      |
//                                                      |
//------------------------------------------------------|
//
//  [ Server side ]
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
//------------------------------------------------------
//
//server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:message_payload")
//
//
//  [ Server side ]
//  Contains only NameSpace of the Interaction event. Format is Utf8
//
//  Attention!
//      All types where format is "Utf8" length is coding in LEB128. You need use ByteArrayDataOutput.writeCurrentString(value: String).
//      This impl used implementation of ByteArrayDataOutput.writeLeb128Integer for correct encode of a String
//
//  The banner on the client side is destroyed ONLY after received reliquary:interact_remove_payload OR is left the game
//
//------------------------------------------------------
//
//server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:interact_payload")
//
//
//  [ Server side ]
//  Contains only NameSpace of the Interaction event. Format is Utf8
//
//  Attention!
//      All types where format is "Utf8" length is coding in LEB128. You need use ByteArrayDataOutput.writeCurrentString(value: String).
//      This impl used implementation of ByteArrayDataOutput.writeLeb128Integer for correct encode of a String
//
//  Destroyed the banner on the client side by NameSpace
//
//------------------------------------------------------
//
//server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:interact_remove_payload")
//
//
//  [ Server side ]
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
//------------------------------------------------------
//
//server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:dialog_payload")
//
//
//  [ Client side ]
//  Contains only version of client mod in format Integer.
//  You can see example code in a union type



data class Client(
    private val id: Int
)


class ClientServersideApi: JavaPlugin() {
    private val clientSet = hashMapOf<Player, Client>()
    private val testSet = hashSetOf<TestInit>()

    override fun onEnable() {
        testSet.add(OnJoinHelloMessageExample(server, this, clientSet))

        testSet.forEach {
            it.init()
        }
    }
}
