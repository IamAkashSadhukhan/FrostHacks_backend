package com.akash.ai_classroom.service;

import java.time.LocalDateTime;
import java.util.*;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.akash.ai_classroom.dto.AIResponse;
import com.akash.ai_classroom.entity.AIChatMessage;
import com.akash.ai_classroom.entity.AIConversation;
import com.akash.ai_classroom.entity.AIQuestion;
import com.akash.ai_classroom.repository.AIChatMessageRepository;
import com.akash.ai_classroom.repository.AIConversationRepository;
import com.akash.ai_classroom.repository.AIQuestionRepository;

@Service
public class AITutorService {

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private AIChatMessageRepository chatRepo;

    @Autowired
    private AIQuestionRepository aiQuestionRepository;

    @Autowired
    private AIConversationRepository conversationRepo;

    public AIResponse ask(String question, Long subjectId, Long classroomId, Long userId) {

        System.out.println("\n🔥🔥 ASK API HIT 🔥🔥");
        System.out.println("Question: " + question);

        // ✅ Save question
        AIQuestion q = new AIQuestion();
        q.setQuestion(question);
        q.setUserId(userId);
        q.setSubjectId(subjectId);
        q.setClassroomId(classroomId);
        aiQuestionRepository.save(q);

        // ✅ Fetch docs
        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(5)
                        .similarityThreshold(0.2)
                        .filterExpression("classroomId == " + classroomId)
                        .build()
        );

        System.out.println("Docs Found: " + docs.size());

        if (docs.isEmpty()) {
            return buildEmptyResponse(userId, classroomId, question);
        }

        // 🔥 LOG ALL DOCS
        int i = 1;
        for (Document d : docs) {
            System.out.println("---- DOC " + i++ + " ----");
            System.out.println(d.getText().substring(0, Math.min(200, d.getText().length())));
            System.out.println("META: " + d.getMetadata());
        }

        // 🔥 FIND BEST DOC (LOWEST DISTANCE)
        Document bestDoc = docs.stream()
                .min(Comparator.comparing(d ->
                        ((Number) d.getMetadata().get("distance")).doubleValue()
                ))
                .orElse(docs.get(0));

        String bestFile = null;
        Integer bestPage = null;

        if (bestDoc.getMetadata() != null) {
            bestFile = String.valueOf(bestDoc.getMetadata().get("fileName"));
            bestPage = ((Number) bestDoc.getMetadata().get("page")).intValue();
        }

        // 🔥 MERGE CONTEXT FROM ALL DOCS
        StringBuilder fullContext = new StringBuilder();
        for (Document d : docs) {
            fullContext.append(d.getText()).append("\n---\n");
        }

        String context = limit(fullContext.toString());

        // 🔥 PROMPT
        String prompt = """
You are a helpful AI tutor.

RULES:
- Answer ONLY from context
- Keep answer short and clear (1-2 lines)
- If not found → say "Not covered"

CONTEXT:
""" + context + """

QUESTION:
""" + question + """

ANSWER:
""";

        String answer = chatClient.prompt(prompt).call().content().trim();

        System.out.println("✅ AI ANSWER: " + answer);
        System.out.println("🏆 BEST SOURCE: " + bestFile + " - Page " + bestPage);

        // ✅ Save conversation
        AIConversation convo = new AIConversation();
        convo.setUserId(userId);
        convo.setClassroomId(classroomId);
        convo.setQuestion(question);
        convo.setCorrectAnswer(answer);
        convo.setContext(context);
        convo.setFileName(bestFile);
        convo.setPage(bestPage);
        convo.setLevel(1);
        convo.setCompleted(false);
        convo.setCreatedAt(LocalDateTime.now());

        conversationRepo.save(convo);

        // ✅ Save chat
        saveChat(userId, classroomId, question, answer);

        // ✅ Response
        AIResponse res = new AIResponse();
        res.setAnswer(answer);
        res.setFileName(bestFile);
        res.setPage(bestPage);

        return res;
    }

    // 🔥 LIMIT CONTEXT
    private String limit(String text) {
        return text.length() > 1000 ? text.substring(0, 1000) : text;
    }

    // 🔥 FALLBACK
    private AIResponse buildEmptyResponse(Long userId, Long classroomId, String question) {

        String msg = "This topic is not covered in the materials.";

        saveChat(userId, classroomId, question, msg);

        AIResponse res = new AIResponse();
        res.setAnswer(msg);

        return res;
    }

    private void saveChat(Long userId, Long classroomId, String question, String answer) {
        chatRepo.save(new AIChatMessage(
                userId,
                classroomId,
                question,
                answer,
                LocalDateTime.now()
        ));
    }
}