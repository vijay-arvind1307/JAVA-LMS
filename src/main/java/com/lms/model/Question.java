package com.lms.model;

import java.util.*;

/**
 * Question – NOT a JPA entity (kept in-memory exactly as original).
 * All 20-question banks for DS, DBMS, ES are preserved verbatim.
 * Grading (out of 20): 20=Full Marks, 15-19=Excellent, 10-14=Moderate, 0-9=Very Poor.
 *
 * Also provides Aiken format parser for faculty-uploaded quiz files.
 */
public class Question {

    private int      questionId;
    private String   subject;
    private String   questionText;
    private String[] options;
    private char     correctOption;

    public Question(int questionId, String subject,
                    String questionText, String[] options, char correctOption) {
        this.questionId    = questionId;
        this.subject       = subject;
        this.questionText  = questionText;
        this.options       = options;
        this.correctOption = correctOption;
    }

    public int      getQuestionId()    { return questionId; }
    public String   getSubject()       { return subject; }
    public String   getQuestionText()  { return questionText; }
    public String[] getOptions()       { return options; }
    public char     getCorrectOption() { return correctOption; }

    public int evaluate(char answer) {
        return (Character.toUpperCase(answer) == correctOption) ? 1 : 0;
    }

    public static String getPerformanceLevel(int score) {
        if (score == 20) return "Full Marks";
        if (score >= 15) return "Excellent";
        if (score >= 10) return "Moderate";
        return "Very Poor";
    }

    public static List<Question> getShuffledBank(String subject) {
        List<Question> bank = new ArrayList<>(getFullBank(subject));
        Collections.shuffle(bank);
        return bank;
    }

    public static Question[] getQuestionBank(String subject) {
        return getFullBank(subject).toArray(new Question[0]);
    }

    /**
     * Parses Aiken format text and returns a list of AikenQuestion objects.
     * Aiken format:
     *   Question text here
     *   A. Option A text
     *   B. Option B text
     *   C. Option C text
     *   D. Option D text
     *   ANSWER: B
     */
    public static List<AikenQuestion> parseAikenFormat(String content, int courseId, String subject) {
        List<AikenQuestion> questions = new ArrayList<>();
        String[] lines = content.split("\\r?\\n");
        
        String questionText = null;
        String optA = null, optB = null, optC = null, optD = null;
        
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;
            
            if (line.toUpperCase().startsWith("ANSWER:")) {
                String ans = line.substring(7).trim().toUpperCase();
                if (questionText != null && optA != null && optB != null) {
                    questions.add(new AikenQuestion(courseId, subject,
                        questionText, optA, optB,
                        optC != null ? optC : "",
                        optD != null ? optD : "",
                        ans));
                }
                questionText = null; optA = null; optB = null; optC = null; optD = null;
            } else if (line.matches("^[Aa][.)\\s].*")) {
                optA = line.replaceFirst("^[Aa][.)\\s]+", "").trim();
            } else if (line.matches("^[Bb][.)\\s].*")) {
                optB = line.replaceFirst("^[Bb][.)\\s]+", "").trim();
            } else if (line.matches("^[Cc][.)\\s].*")) {
                optC = line.replaceFirst("^[Cc][.)\\s]+", "").trim();
            } else if (line.matches("^[Dd][.)\\s].*")) {
                optD = line.replaceFirst("^[Dd][.)\\s]+", "").trim();
            } else {
                // It's a question line
                if (questionText == null) {
                    questionText = line;
                }
            }
        }
        return questions;
    }

    // ── 20-question banks (verbatim from original) ────────────────────────────

    private static List<Question> getFullBank(String subject) {
        subject = subject.toUpperCase();
        List<Question> bank = new ArrayList<>();

        if (subject.equals("DS")) {
            bank.add(new Question(1,  "DS", "Which data structure uses LIFO order?",
                new String[]{"Queue","Stack","Tree","Graph"}, 'B'));
            bank.add(new Question(2,  "DS", "Which traversal visits root first?",
                new String[]{"Inorder","Postorder","Preorder","Level-order"}, 'C'));
            bank.add(new Question(3,  "DS", "Array index starts at?",
                new String[]{"1","0","-1","Depends"}, 'B'));
            bank.add(new Question(4,  "DS", "Queue follows which principle?",
                new String[]{"LIFO","FILO","FIFO","LILO"}, 'C'));
            bank.add(new Question(5,  "DS", "Linked list node contains?",
                new String[]{"Data only","Pointer only","Data & Pointer","None"}, 'C'));
            bank.add(new Question(6,  "DS", "Binary search requires array to be?",
                new String[]{"Sorted","Unsorted","Circular","Linked"}, 'A'));
            bank.add(new Question(7,  "DS", "Height of a full binary tree with n levels?",
                new String[]{"n","n-1","2n","log n"}, 'B'));
            bank.add(new Question(8,  "DS", "Which is NOT a linear data structure?",
                new String[]{"Array","Stack","Queue","Tree"}, 'D'));
            bank.add(new Question(9,  "DS", "Stack overflow occurs when?",
                new String[]{"Empty stack pop","Full stack push","Null pointer","None"}, 'B'));
            bank.add(new Question(10, "DS", "Hashing resolves collision using?",
                new String[]{"Chaining","Merging","Sorting","Indexing"}, 'A'));
            bank.add(new Question(11, "DS", "Which structure is used in BFS traversal?",
                new String[]{"Stack","Queue","Heap","Graph"}, 'B'));
            bank.add(new Question(12, "DS", "Inorder traversal of BST gives?",
                new String[]{"Random order","Sorted order","Reverse order","Level order"}, 'B'));
            bank.add(new Question(13, "DS", "A deque is?",
                new String[]{"Double-ended queue","Double queue","Dual entry queue","Directed queue"}, 'A'));
            bank.add(new Question(14, "DS", "Which notation is used for stack expression?",
                new String[]{"Infix","Postfix","Both","None"}, 'B'));
            bank.add(new Question(15, "DS", "Priority queue orders by?",
                new String[]{"FIFO","LIFO","Priority value","Insertion time"}, 'C'));
            bank.add(new Question(16, "DS", "A graph with no cycles is called?",
                new String[]{"DAG","Tree","Network","Path"}, 'A'));
            bank.add(new Question(17, "DS", "Which sort has O(n log n) average time?",
                new String[]{"Bubble","Selection","Merge","Insertion"}, 'C'));
            bank.add(new Question(18, "DS", "A min-heap root contains?",
                new String[]{"Maximum value","Minimum value","Median","Random"}, 'B'));
            bank.add(new Question(19, "DS", "Circular linked list differs from singly linked list by?",
                new String[]{"Last node points to head","No head","No tail","None"}, 'A'));
            bank.add(new Question(20, "DS", "Time complexity of binary search is?",
                new String[]{"O(n)","O(log n)","O(n^2)","O(1)"}, 'B'));
            return bank;
        }

        if (subject.equals("DBMS")) {
            bank.add(new Question(1,  "DBMS", "Full form of DBMS?",
                new String[]{"Data Base Management System","Data Binary Mapping System","Database Multiple Selection","None"}, 'A'));
            bank.add(new Question(2,  "DBMS", "Primary key uniquely identifies?",
                new String[]{"Table","Row","Column","Database"}, 'B'));
            bank.add(new Question(3,  "DBMS", "SQL stands for?",
                new String[]{"Structured Query Language","Simple Query Language","Standard Query Logic","None"}, 'A'));
            bank.add(new Question(4,  "DBMS", "Which is a DDL command?",
                new String[]{"SELECT","INSERT","CREATE","UPDATE"}, 'C'));
            bank.add(new Question(5,  "DBMS", "Foreign key references?",
                new String[]{"Same table","Primary key of another table","Index","None"}, 'B'));
            bank.add(new Question(6,  "DBMS", "Normalization reduces?",
                new String[]{"Data","Redundancy","Queries","Tables"}, 'B'));
            bank.add(new Question(7,  "DBMS", "ACID stands for?",
                new String[]{"Atomicity Consistency Isolation Durability","All Correct In Database","None","Both A & C"}, 'A'));
            bank.add(new Question(8,  "DBMS", "Which join returns all rows from both tables?",
                new String[]{"Inner Join","Left Join","Right Join","Full Outer Join"}, 'D'));
            bank.add(new Question(9,  "DBMS", "Which command removes all rows?",
                new String[]{"DELETE","DROP","TRUNCATE","REMOVE"}, 'C'));
            bank.add(new Question(10, "DBMS", "ER diagram stands for?",
                new String[]{"Entity Relationship","Entity Record","Element Relation","None"}, 'A'));
            bank.add(new Question(11, "DBMS", "Which normal form removes partial dependencies?",
                new String[]{"1NF","2NF","3NF","BCNF"}, 'B'));
            bank.add(new Question(12, "DBMS", "A view in DBMS is?",
                new String[]{"Physical table","Virtual table","Index","Constraint"}, 'B'));
            bank.add(new Question(13, "DBMS", "Which command is used to add rows?",
                new String[]{"ADD","INSERT","UPDATE","MODIFY"}, 'B'));
            bank.add(new Question(14, "DBMS", "Referential integrity is enforced by?",
                new String[]{"Primary key","Foreign key","Unique key","Index"}, 'B'));
            bank.add(new Question(15, "DBMS", "Which keyword removes duplicates in SELECT?",
                new String[]{"UNIQUE","DISTINCT","FILTER","DIFFERENT"}, 'B'));
            bank.add(new Question(16, "DBMS", "A transaction ends with?",
                new String[]{"END","COMMIT or ROLLBACK","CLOSE","STOP"}, 'B'));
            bank.add(new Question(17, "DBMS", "COUNT() function returns?",
                new String[]{"Sum","Average","Number of rows","Maximum"}, 'C'));
            bank.add(new Question(18, "DBMS", "Which is a NoSQL database?",
                new String[]{"MySQL","Oracle","MongoDB","PostgreSQL"}, 'C'));
            bank.add(new Question(19, "DBMS", "Index in DBMS improves?",
                new String[]{"Storage","Search speed","Security","Backup"}, 'B'));
            bank.add(new Question(20, "DBMS", "Which clause filters grouped results?",
                new String[]{"WHERE","HAVING","GROUP BY","ORDER BY"}, 'B'));
            return bank;
        }

        if (subject.equals("ES")) {
            bank.add(new Question(1,  "ES", "ES stands for in embedded context?",
                new String[]{"Embedded System","External Server","Edge Storage","None"}, 'A'));
            bank.add(new Question(2,  "ES", "Microcontroller contains?",
                new String[]{"CPU only","CPU+Memory+I/O","Memory only","I/O only"}, 'B'));
            bank.add(new Question(3,  "ES", "RTOS stands for?",
                new String[]{"Real-Time Operating System","Remote Task OS","Run-Time Output System","None"}, 'A'));
            bank.add(new Question(4,  "ES", "GPIO stands for?",
                new String[]{"General Purpose Input Output","Global Process I/O","Graph Processing I/O","None"}, 'A'));
            bank.add(new Question(5,  "ES", "Flash memory is?",
                new String[]{"Volatile","Non-volatile","Semi-volatile","None"}, 'B'));
            bank.add(new Question(6,  "ES", "Watchdog timer is used to?",
                new String[]{"Measure time","Reset on hang","Count events","None"}, 'B'));
            bank.add(new Question(7,  "ES", "Assembly language is?",
                new String[]{"High-level","Machine-level","Low-level","Mid-level"}, 'C'));
            bank.add(new Question(8,  "ES", "PWM stands for?",
                new String[]{"Pulse Width Modulation","Power Wave Module","None","Both"}, 'A'));
            bank.add(new Question(9,  "ES", "UART is a?",
                new String[]{"Protocol","Hardware","Memory","None"}, 'A'));
            bank.add(new Question(10, "ES", "Bootloader does what?",
                new String[]{"Loads OS","Compiles code","Formats memory","None"}, 'A'));
            bank.add(new Question(11, "ES", "SPI stands for?",
                new String[]{"Serial Peripheral Interface","System Program Interface","Signal Processing Input","None"}, 'A'));
            bank.add(new Question(12, "ES", "I2C uses how many wires?",
                new String[]{"1","2","3","4"}, 'B'));
            bank.add(new Question(13, "ES", "RAM in embedded systems is?",
                new String[]{"Non-volatile","Volatile","Both","Neither"}, 'B'));
            bank.add(new Question(14, "ES", "An interrupt is?",
                new String[]{"A loop","A signal to CPU","A memory block","A register"}, 'B'));
            bank.add(new Question(15, "ES", "ADC converts?",
                new String[]{"Digital to Analog","Analog to Digital","Bit to Byte","None"}, 'B'));
            bank.add(new Question(16, "ES", "Which is a real-time OS?",
                new String[]{"Windows","FreeRTOS","Android","Linux Desktop"}, 'B'));
            bank.add(new Question(17, "ES", "A sensor in embedded systems?",
                new String[]{"Outputs action","Measures physical parameter","Stores data","Controls power"}, 'B'));
            bank.add(new Question(18, "ES", "Throughput in embedded systems means?",
                new String[]{"Power consumed","Data processed per unit time","Clock speed","Memory size"}, 'B'));
            bank.add(new Question(19, "ES", "Which bus is used in PC motherboards?",
                new String[]{"I2C","SPI","PCI","UART"}, 'C'));
            bank.add(new Question(20, "ES", "Embedded system is typically?",
                new String[]{"General purpose","Special purpose","Multi-purpose","None"}, 'B'));
            return bank;
        }

        return bank;
    }
}
