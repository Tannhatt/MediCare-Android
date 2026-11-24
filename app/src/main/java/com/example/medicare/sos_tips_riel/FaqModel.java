package com.example.medicare.sos_tips_riel;

/**
 * Model đại diện cho một câu hỏi thường gặp (FAQ).
 */
public class FaqModel {
    private String question;
    private String answer;

    public FaqModel(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    public String getQuestion() { return question; }
    public String getAnswer() { return answer; }
}