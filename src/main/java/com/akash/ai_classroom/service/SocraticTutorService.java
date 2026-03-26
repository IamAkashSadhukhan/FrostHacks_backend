package com.akash.ai_classroom.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.akash.ai_classroom.dto.AIResponse;

@Service
public class SocraticTutorService {

    @Autowired
    private ChatClient chatClient;

    // 🔥 LIMIT TEXT (VERY IMPORTANT)
    private String limit(String text) {
        if (text == null) return "";
        return text.length() > 800 ? text.substring(0, 800) : text;
    }

    // 🔥 CLEAN OUTPUT (STRICT CONTROL)
    private String cleanOutput(String output) {

        if (output == null || output.isEmpty()) {
            return "Conceptual Cue: Think again\nGuiding Question: What is it?";
        }

        String[] lines = output.split("\\n");

        String cue = "Conceptual Cue: Think again";
        String question = "Guiding Question: What is it?";

        if (lines.length >= 2) {
            cue = lines[0].trim();
            question = lines[1].trim();

            // limit cue length
            if (cue.length() > 120) {
                cue = cue.substring(0, 120);
            }

            // limit question words
            String qText = question.replace("Guiding Question:", "").trim();
            String[] words = qText.split(" ");

            if (words.length > 8) {
                qText = String.join(" ", java.util.Arrays.copyOfRange(words, 0, 8));
            }

            question = "Guiding Question: " + qText;
        }

        return cue + "\n" + question;
    }

    // 🔥 FIRST QUESTION
    public String convertToSocratic(AIResponse baseResponse, String question) {

        String context = limit(baseResponse.getContext()); // 🔥 FIX
        String reference = "(Refer Page " + baseResponse.getPage() + " of " + baseResponse.getFileName() + ")";

        String prompt = """
You are a STRICT school teacher.

OUTPUT FORMAT:
Conceptual Cue: <short hint>
Guiding Question: <short question>

RULES:
- ONLY 2 lines
- NO explanation
- NO apology
- SIMPLE English

BEHAVIOR:
- Never give answer
- If new → tell to read page

REFERENCE:
""" + reference + """

CONTEXT:
""" + context + """

QUESTION:
""" + question + """

FINAL OUTPUT:
ONLY 2 LINES
""";

        return cleanOutput(chatClient.prompt(prompt).call().content());
    }

    // 🔥 NEXT STEP (FIXED)
    public String nextStep(
            String context,
            String correctAnswer,
            String studentAnswer,
            int level,
            String fileName,
            Integer page
    ) {

        String safeContext = limit(context);        // 🔥 FIX
        String safeAnswer = limit(correctAnswer);   // 🔥 FIX
        String safeStudent = limit(studentAnswer);  // 🔥 FIX

        String reference = "(Refer Page " + page + " of " + fileName + ")";

        String prompt = """
You are a STRICT teacher.

OUTPUT FORMAT:
Conceptual Cue: <short hint>
Guiding Question: <short question>

RULES:
- ONLY 2 lines
- NO explanation
- SIMPLE English

BEHAVIOR:
- If correct → go deeper
- If wrong → simplify + suggest reading

REFERENCE:
""" + reference + """

CONTEXT:
""" + safeContext + """

CORRECT:
""" + safeAnswer + """

STUDENT:
""" + safeStudent + """

LEVEL:
""" + level + """

FINAL OUTPUT:
ONLY 2 LINES
""";

        return cleanOutput(chatClient.prompt(prompt).call().content());
    }
}