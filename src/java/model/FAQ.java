package model;

import java.io.Serializable;

/**
 * FAQ entity for automated keyword matching in live chat.
 */
public class FAQ implements Serializable {
    private static final long serialVersionUID = 1L;

    private int faqID;
    private String category;
    private String questionKeyword;
    private String simulatedAnswerText;

    public FAQ() {
    }

    public FAQ(int faqID, String category, String questionKeyword, String simulatedAnswerText) {
        this.faqID = faqID;
        this.category = category;
        this.questionKeyword = questionKeyword;
        this.simulatedAnswerText = simulatedAnswerText;
    }

    public int getFaqID() {
        return faqID;
    }

    public void setFaqID(int id) {
        this.faqID = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getQuestionKeyword() {
        return questionKeyword;
    }

    public void setQuestionKeyword(String questionKeyword) {
        this.questionKeyword = questionKeyword;
    }

    public String getSimulatedAnswerText() {
        return simulatedAnswerText;
    }

    public void setSimulatedAnswerText(String simulatedAnswerText) {
        this.simulatedAnswerText = simulatedAnswerText;
    }
}
