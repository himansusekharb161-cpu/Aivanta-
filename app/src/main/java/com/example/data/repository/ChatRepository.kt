package com.example.data.repository

import com.example.data.local.ChatDao
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSession
import com.example.data.model.MessageSender
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ChatRepository(private val chatDao: ChatDao) {

    val allSessions: Flow<List<ChatSession>> = chatDao.getAllSessions().map { entities ->
        entities.map { entity ->
            ChatSession(
                id = entity.id,
                title = entity.title,
                category = entity.category,
                agentId = entity.agentId,
                lastMessage = entity.lastMessage,
                timestamp = entity.timestamp
            )
        }
    }

    fun getMessagesForSession(sessionId: Long): Flow<List<ChatMessage>> {
        return chatDao.getMessagesForSession(sessionId).map { entities ->
            entities.map { entity ->
                ChatMessage(
                    id = entity.id,
                    sessionId = entity.sessionId,
                    sender = try {
                        MessageSender.valueOf(entity.sender)
                    } catch (e: Exception) {
                        MessageSender.AI
                    },
                    content = entity.content,
                    codeContent = entity.codeContent,
                    codeLanguage = entity.codeLanguage,
                    imageDrawableName = entity.imageDrawableName,
                    isImageResult = entity.isImageResult,
                    timestamp = entity.timestamp
                )
            }
        }
    }

    suspend fun getSessionById(sessionId: Long): ChatSession? {
        val entity = chatDao.getSessionById(sessionId) ?: return null
        return ChatSession(
            id = entity.id,
            title = entity.title,
            category = entity.category,
            agentId = entity.agentId,
            lastMessage = entity.lastMessage,
            timestamp = entity.timestamp
        )
    }

    suspend fun createSession(title: String, category: String, agentId: String): Long {
        val entity = ChatSessionEntity(
            title = title,
            category = category,
            agentId = agentId,
            lastMessage = "",
            timestamp = System.currentTimeMillis()
        )
        return chatDao.insertSession(entity)
    }

    suspend fun updateSessionLastMessage(sessionId: Long, lastMessage: String) {
        val existing = chatDao.getSessionById(sessionId) ?: return
        chatDao.updateSession(
            existing.copy(
                lastMessage = lastMessage,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun addMessage(
        sessionId: Long,
        sender: MessageSender,
        content: String,
        codeContent: String? = null,
        codeLanguage: String? = null,
        imageDrawableName: String? = null,
        isImageResult: Boolean = false
    ): Long {
        val entity = ChatMessageEntity(
            sessionId = sessionId,
            sender = sender.name,
            content = content,
            codeContent = codeContent,
            codeLanguage = codeLanguage,
            imageDrawableName = imageDrawableName,
            isImageResult = isImageResult,
            timestamp = System.currentTimeMillis()
        )
        val msgId = chatDao.insertMessage(entity)
        updateSessionLastMessage(sessionId, content.take(60))
        return msgId
    }

    suspend fun deleteSession(sessionId: Long) {
        chatDao.deleteSession(sessionId)
    }

    suspend fun clearAllHistory() {
        chatDao.deleteAllSessions()
    }

    suspend fun seedInitialDataIfEmpty() {
        val count = try {
            chatDao.getSessionById(1L)
        } catch (e: Exception) {
            null
        }
        if (count == null) {
            // Seed session 1: Photosynthesis process (Biology)
            val s1 = chatDao.insertSession(
                ChatSessionEntity(
                    id = 1L,
                    title = "Photosynthesis process",
                    category = "Biology",
                    agentId = "chat",
                    lastMessage = "Photosynthesis is the process used by plants...",
                    timestamp = System.currentTimeMillis() - 120_000
                )
            )
            chatDao.insertMessage(
                ChatMessageEntity(
                    sessionId = s1,
                    sender = MessageSender.USER.name,
                    content = "Explain photosynthesis in simple words.",
                    codeContent = null,
                    codeLanguage = null,
                    imageDrawableName = null,
                    isImageResult = false,
                    timestamp = System.currentTimeMillis() - 120_000
                )
            )
            chatDao.insertMessage(
                ChatMessageEntity(
                    sessionId = s1,
                    sender = MessageSender.AI.name,
                    content = "Photosynthesis is the process used by plants to make their own food. They use sunlight, water, and carbon dioxide to produce glucose (food) and oxygen.",
                    codeContent = null,
                    codeLanguage = null,
                    imageDrawableName = "photosynthesis_diagram",
                    isImageResult = false,
                    timestamp = System.currentTimeMillis() - 100_000
                )
            )

            // Seed session 2: Python code for login (Coding)
            val s2 = chatDao.insertSession(
                ChatSessionEntity(
                    id = 2L,
                    title = "Python code for login",
                    category = "Coding",
                    agentId = "code",
                    lastMessage = "Write a Python code to check prime number",
                    timestamp = System.currentTimeMillis() - 600_000
                )
            )
            chatDao.insertMessage(
                ChatMessageEntity(
                    sessionId = s2,
                    sender = MessageSender.USER.name,
                    content = "Write a Python code to check prime number.",
                    codeContent = null,
                    codeLanguage = null,
                    imageDrawableName = null,
                    isImageResult = false,
                    timestamp = System.currentTimeMillis() - 600_000
                )
            )
            val primeCode = """def is_prime(n):
    if n <= 1:
        return False
    if n <= 3:
        return True
    if n % 2 == 0 or n % 3 == 0:
        return False
    i = 5
    while i * i <= n:
        if n % i == 0 or n % (i + 2) == 0:
            return False
        i += 6
    return True

num = int(input("Enter a number: "))
if is_prime(num):
    print("Prime Number")
else:
    print("Not a Prime Number")"""
            chatDao.insertMessage(
                ChatMessageEntity(
                    sessionId = s2,
                    sender = MessageSender.AI.name,
                    content = "Here is an optimized Python function using the 6k ± 1 primality test algorithm to check if a number is prime:",
                    codeContent = primeCode,
                    codeLanguage = "python",
                    imageDrawableName = null,
                    isImageResult = false,
                    timestamp = System.currentTimeMillis() - 580_000
                )
            )
        }
    }
}
