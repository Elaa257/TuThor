package de.thm.mni.tuthor.chat

import de.thm.mni.tuthor.auth.getAuthenticatedUser
import de.thm.mni.tuthor.auth.requireSameIdOrAdmin
import de.thm.mni.tuthor.messages.MessageCreateDTO
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

class ChatController (val route : Route) {
    val service = ChatService()
    val path = "/chat"

    fun routes(){
        createChat()
        sendMessage()
        getChat()
        deleteChat()
    }
    fun createChat() {
            route.route(path) {
                authenticate {
                    //TODO: OpenApi
                post {
                    val chat = call.receive<ChatCreateDTO>()
                    requireSameIdOrAdmin(listOf(chat.user1, chat.user2))
                    call.respond(HttpStatusCode.OK, service.createChat(chat))
                }
            }
        }
    }
    fun sendMessage() {
        route.route(path) {
            authenticate {
                //TODO: OpenAPI, check if Chat exists
                post("/{chatId}/message") {
                    val chatId = call.parameters["chatId"]?.toInt() ?: throw BadRequestException("Bad Request")
                    val message = call.receive<MessageCreateDTO>()
                    val user = getAuthenticatedUser()
                    val response = service.addMessage(
                        message = message.content,
                        user = user,
                        chatId = chatId,
                    )
                    call.respond(HttpStatusCode.OK,response)
                }
            }
        }
    }
    fun getChat(){
        route.route(path){
            authenticate {
                //TODO OpenAPI
                get("/{chatId}/messages"){
                    val user = getAuthenticatedUser()
                    val chatId = call.parameters["chatId"]?.toInt() ?: throw BadRequestException("Bad Request")
                    val messages = service.getChatMessages(user, chatId = chatId)
                    call.respond(HttpStatusCode.OK, messages)
                }
                //TODO OpenAPI
                get("/{chatId}"){
                    val user = getAuthenticatedUser()
                    val chatId = call.parameters["chatId"]?.toInt() ?: throw BadRequestException("Bad Request")
                    val chat = service.getChat(chatId)
                }

            }
        }
    }
    fun deleteChat(){
        route.route(path){
            authenticate {
                delete("/{chatId}"){
                    val user = getAuthenticatedUser()
                    val chatId = call.parameters["chatId"]?.toIntOrNull() ?: throw BadRequestException("Bad Request")
                    service.deleteChat(chatId, user)
                    call.respond(HttpStatusCode.OK, "chat number $chatId has been deleted")
                }
            }
        }
    }

}