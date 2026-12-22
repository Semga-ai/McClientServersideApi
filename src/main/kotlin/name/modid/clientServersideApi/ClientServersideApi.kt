package name.modid.clientServersideApi

import name.modid.clientServersideApi.example.MultiClientResponseExample
import name.modid.clientServersideApi.example.OnJoinHelloMessageExample
import name.modid.clientServersideApi.example.OnJoinInteractMessageExample
import name.modid.clientServersideApi.example.TestInit
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin


//
//  В документации используется смесь английского с русским, так как писать документацию сети или подобных мест намного проще на английском,
//  Но объяснять код, возможные ошибки, рекомендации намного проще на русском.
//



//
//------------------------------------------------------|
//                                                      |
//                                                      |
//               >>  All payload types <<               |
//                                                      |
//                                                      |
//------------------------------------------------------|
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
//  Attention!
//      All types where format is "Utf8" length is coding in LEB128. You need use ByteArrayDataOutput.writeCurrentString(value: String).
//      This impl used implementation of ByteArrayDataOutput.writeLeb128Integer for correct encode of a String
//
//  The message on the client side is destroyed after 10000 millis
//
//
//
//------------------------------------------------------
//
//
//
//server.messenger.registerOutgoingPluginChannel(plugin, "reliquary:interact_payload")
//
//
//  [ Server side ]
//  See the structure:
//      Utf8: name space
//      Int: id (If == 0 delete all interactions, else only by id),
//      Bool: is remove
//
//  Attention!
//      All types where format is "Utf8" length is coding in LEB128. You need use ByteArrayDataOutput.writeCurrentString(value: String).
//      This impl used implementation of ByteArrayDataOutput.writeLeb128Integer for correct encode of a String
//
//  Destroyed or created the interaction on the client side by id
//
//
//
//------------------------------------------------------    <<                  >>  ------------------------------------------------------
//------------------------------------------------------   << Client side here!! >> ------------------------------------------------------
//------------------------------------------------------    <<                  >>  ------------------------------------------------------
//
//
//
//  [ Client side ]
//  Contains only version of client mod in format Integer.
//
//server.messenger.registerIncomingPluginChannel(plugin, "reliquary:client_hello_payload", {_, plr, payload ->
//
//
//
//------------------------------------------------------
//
//
//
//  [ Client side ]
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
//
//
//  See examples in MultiClientResponseExample
//server.messenger.registerIncomingPluginChannel(plugin, "reliquary:client_response", {_, plr, payload ->




data class Client(
    private val id: Int
)


class ClientServersideApi: JavaPlugin() {
    private val clientSet = hashMapOf<Player, Client>()
    private val testSet = hashSetOf<TestInit>()

    override fun onEnable() {
        testSet.add(OnJoinHelloMessageExample(server, this, clientSet))
        testSet.add(OnJoinInteractMessageExample(server, this, clientSet))
        testSet.add(MultiClientResponseExample(server, this, clientSet))

        testSet.forEach {
            it.init()
        }
    }
}
