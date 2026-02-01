package de.thm.mni.tuthor.chat

import de.thm.mni.tuthor.auth.getAuthenticatedUser
import de.thm.mni.tuthor.chat.models.ChatCreateDTO
import de.thm.mni.tuthor.chat.models.MessageCreateDTO
import de.thm.mni.tuthor.chat.models.ChatViewResponseDTO
import de.thm.mni.tuthor.chat.models.ChatResponseDTO
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*

class ChatController(val route: Route) {
    val service = ChatService()
    val path = "/chat"

    fun routes() {
        createChat()
        sendMessage()
        getChat()
        deleteChat()
        getUserChats()
        chatWebSocket()
        chatOverviewWebSocket()
    }

    fun chatWebSocket() {
        route.authenticate {
            webSocket("/chat/{chatId}/ws") {
                val chatId = call.parameters["chatId"]?.toIntOrNull()
                    ?: return@webSocket close(CloseReason(CloseReason.Codes.CANNOT_ACCEPT, "Invalid chatId"))

                val user = getAuthenticatedUser()

                if (!service.userIsInChat(chatId, user.id)) {
                    close(CloseReason(CloseReason.Codes.VIOLATED_POLICY, "Forbidden"))
                    return@webSocket
                }

                service.join(chatId, this)
                val wasRead = service.markChatAsRead(chatId, user.id)

                if (wasRead) {
                    service.broadcastChatAsRead(chatId, user)
                }

                try {
                    for (frame in incoming) {
                        if (frame is Frame.Text) {
                            val content = frame.readText()

                            val message = service.addMessage(
                                chatId = chatId,
                                user = user,
                                message = content
                            )

                            service.broadcast(chatId, message)
                            service.broadcastChatOverviewUpdate(user, chatId, message)
                        }
                    }
                } finally {
                    service.leave(chatId, this)
                }
            }
        }
    }

    fun chatOverviewWebSocket() {
        route.authenticate {
            webSocket("/chat/overview/ws") {

                service.addSessionToOverview(this)
                try {
                    for (frame in incoming) {
                        if (frame is Frame.Text) {
                            val text = frame.readText()
                            println("Overview socket received: $text")
                        }
                    }
                } finally {
                    service.removeSessionFromOverview(this)
                }
            }
        }
    }

    fun createChat() {
        route.route(path) {
            authenticate {
                /**
                 * Create a new chat between two users
                 * @body application/json [ChatCreateDTO] The chat creation data
                 * @response 200 [ChatResponseDTO] Chat created
                 * @response 400 The request was invalid
                 * @tag Chat
                 */
                post {
                    val chat = call.receive<ChatCreateDTO>()
                    call.respond(HttpStatusCode.OK, service.createChat(chat, getAuthenticatedUser()))
                }
            }
        }
    }

    fun sendMessage() {
        route.route(path) {
            authenticate {
                /**
                 * Send a message to a chat
                 * @path chatId The ID of the chat
                 * @body application/json [MessageCreateDTO] The message content
                 * @response 200 [de.thm.mni.tuthor.chat.models.MessageResponseDTO] Message sent
                 * @response 400 Invalid chatId or request body
                 * @tag Chat
                 */
                post("/{chatId}/message") {
                    val chatId = call.parameters["chatId"]?.toInt() ?: throw BadRequestException("Bad Request")
                    val message = call.receive<MessageCreateDTO>()
                    val user = getAuthenticatedUser()
                    val response = service.addMessage(
                        message = message.content,
                        user = user,
                        chatId = chatId,
                    )
                    call.respond(HttpStatusCode.OK, response)
                }
            }
        }
    }

    fun getChat() {
        route.route(path) {
            authenticate {
                /**
                 * Get all messages from a chat
                 * @path chatId The ID of the chat
                 * @response 200  [de.thm.mni.tuthor.chat.models.MessageResponseDTO] List of chat messages
                 * @response 400 Invalid chatId
                 * @tag Chat
                 */
                get("/{chatId}/messages") {
                    val user = getAuthenticatedUser()
                    val chatId = call.parameters["chatId"]?.toInt() ?: throw BadRequestException("Bad Request")
                    val messages = service.getChatMessages(user, chatId = chatId)
                    call.respond(HttpStatusCode.OK, messages)
                }

                /**
                 * Get chat details
                 * @path chatId The ID of the chat
                 * @response 200 [ChatResponseDTO] Chat details
                 * @response 400 Invalid chatId
                 * @tag Chat
                 */
                get("/{chatId}") {
                    val chatId = call.parameters["chatId"]?.toInt() ?: throw BadRequestException("Bad Request")
                    val chat = service.getChat(chatId, getAuthenticatedUser())
                    call.respond(HttpStatusCode.OK, chat)
                }
            }
        }
    }

    fun deleteChat() {
        route.route(path) {
            authenticate {
                /**
                 * Delete a chat
                 * @path chatId The ID of the chat to delete
                 * @response 200 Chat deleted successfully
                 * @response 400 Invalid chatId
                 * @tag Chat
                 */
                delete("/{chatId}") {
                    val user = getAuthenticatedUser()
                    val chatId = call.parameters["chatId"]?.toIntOrNull() ?: throw BadRequestException("Bad Request")
                    service.deleteChat(chatId, user)
                    call.respond(HttpStatusCode.OK, "chat number $chatId has been deleted")
                }
            }
        }
    }

    fun getUserChats() {
        route.route(path) {
            authenticate {
                /**
                 * get all chats belonging to the logged in user
                 * @response 200 [ChatViewResponseDTO] List of all the users Chats, sorted by most recent message
                 * @tag Chat
                 */
                get {
                    val user = getAuthenticatedUser()
                    val response = service.getUserChats(user)
                    call.respond(HttpStatusCode.OK, response)
                }
            }
        }
    }
}