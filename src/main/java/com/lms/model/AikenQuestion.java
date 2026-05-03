package com.lms.model;

import jakarta.persistence.*;

/**
 * Stores a single parsed question from a faculty-uploaded Aiken-format quiz file.
 * Aiken format:
 *   Question text
 *   A. Option A
 *   B. Option B
 *   C. Option C
 *   D. Option D
 *   ANSWER: B
 */
@Entity
@Table(name = "aiken_questions")
public class AikenQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_id", nullable = false)
    private int courseId;

    @Column(name = "subject", nullable = false)
    private String subject;

    @Column(name = "question_text", nullable = false, length = 2000)
    private String questionText;

    @Column(name = "option_a", length = 500)
    private String optionA;

    @Column(name = "option_b", length = 500)
    private String optionB;

    @Column(name = "option_c", length = 500)
    private String optionC;

    @Column(name = "option_d", length = 500)
    private String optionD;

    @Column(name = "correct_answer", nullable = false)
    private String correctAnswer; // A, B, C, or D

    public AikenQuestion() {}

    public AikenQuestion(int courseId, String subject, String questionText,
                         String optionA, String optionB, String optionC, String optionD,
                         String correctAnswer) {
        this.courseId     = courseId;
        this.subject      = subject;
        this.questionText = questionText;
        this.optionA      = optionA;
        this.optionB      = optionB;
        this.optionC      = optionC;
        this.optionD      = optionD;
        this.correctAnswer = correctAnswer;
    }

    public Long   getId()            { return id; }
    public int    getCourseId()      { return courseId; }
    public String getSubject()       { return subject; }
    public String getQuestionText()  { return questionText; }
    public String getOptionA()       { return optionA; }
    public String getOptionB()       { return optionB; }
    public String getOptionC()       { return optionC; }
    public String getOptionD()       { return optionD; }
    public String getCorrectAnswer() { return correctAnswer; }

    public void setId(Long id)                  { this.id = id; }
    public void setCourseId(int cid)            { this.courseId = cid; }
    public void setSubject(String s)            { this.subject = s; }
    public void setQuestionText(String t)       { this.questionText = t; }
    public void setOptionA(String a)            { this.optionA = a; }
    public void setOptionB(String b)            { this.optionB = b; }
    public void setOptionC(String c)            { this.optionC = c; }
    public void setOptionD(String d)            { this.optionD = d; }
    public void setCorrectAnswer(String ans)    { this.correctAnswer = ans; }

    /** Evaluates student answer (case-insensitive). */
    public int evaluate(String studentAnswer) {
        return correctAnswer.trim().equalsIgnoreCase(studentAnswer.trim()) ? 1 : 0;
    }

    public String[] getOptionsArray() {
        return new String[]{optionA, optionB, optionC, optionD};
    }
}
