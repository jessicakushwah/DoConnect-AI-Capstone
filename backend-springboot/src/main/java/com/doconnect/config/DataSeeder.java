package com.doconnect.config;


import com.doconnect.entity.*;
import com.doconnect.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final BlogPostRepository blogs;
    private final ChatRoomRepository rooms;
    private final QuestionRepository questions;
    private final AnswerRepository answers;
    private final TagRepository tags;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, BlogPostRepository blogs, ChatRoomRepository rooms, QuestionRepository questions, AnswerRepository answers, TagRepository tags, PasswordEncoder encoder) {
        this.users = users;
        this.blogs = blogs;
        this.rooms = rooms;
        this.questions = questions;
        this.answers = answers;
        this.tags = tags;
        this.encoder = encoder;
    }

    public void run(String... args) {
        User admin = users.findByEmail("admin@doconnect.ai").orElseGet(() -> {
            User user = new User();
            user.setName("DoConnect Admin");
            user.setEmail("admin@doconnect.ai");
            user.setPassword(encoder.encode("admin123"));
            user.setRole(Role.ADMIN);
            user.setReputation(1000);
            return users.save(user);
        });
        if (rooms.count() == 0) {
            ChatRoom room = new ChatRoom();
            room.setName("General Discussion");
            room.setTopic("Project help and coding doubts");
            rooms.save(room);
        }
        if (questions.count() == 0) {
            addQuestion(admin, "How does JWT authentication work in a Spring Boot and React full stack app?", "I am building a Java full stack project with React, Spring Boot and MySQL. I want to understand the exact login flow from frontend form to backend JWT token and protected routes.", "JWT login starts when React sends email and password to Spring Boot. Spring Security validates the user, creates a signed token, and sends it back to React. React stores the token and attaches it in the Authorization header for protected APIs. The backend reads the token in a filter, validates it, and allows access based on the USER, MODERATOR or ADMIN role.", "java", "spring-boot", "react", "jwt", "full-stack");
            addQuestion(admin, "How can I connect Spring Boot with MySQL using JPA repositories?", "My backend needs to save users, questions, answers, tags and blog posts in MySQL. What is the proper structure for entity, repository, service and controller layers?", "Create entity classes for database tables, then make JpaRepository interfaces for each entity. Keep business logic in service classes and expose only required operations through controllers. In application.properties, configure the MySQL URL, root username and password, then let Hibernate update tables from entity relationships.", "spring-boot", "mysql", "jpa", "java-backend");
            addQuestion(admin, "How can AI suggest tags for Java, Python and backend questions?", "I want an AI feature that reads the question title and description, then suggests tags like java, spring-boot, python, ai, mysql or react.", "A simple AI recommendation engine can scan important keywords from the question text and map them to tags. For example, JWT and login can suggest security, Spring and controller can suggest spring-boot, and pandas or model can suggest python or ai. For a capstone, this rule based NLP approach is easy to explain and works without paid API keys.", "ai", "nlp", "python", "recommendation", "tags");
            addQuestion(admin, "What is the difference between DTO, Entity, Repository and Service in Spring Boot?", "I often get confused about why Spring Boot projects use many layers. Where should request data, database fields, queries and business logic be written?", "Entity classes represent database tables. DTOs carry request or response data without exposing the full database model. Repositories talk to the database. Services contain business logic such as validation, moderation checks and saving related records. Controllers should stay thin and call services.", "spring-boot", "dto", "java", "backend");
            addQuestion(admin, "How do WebSockets help in a real-time chat feature for a Java full stack project?", "My capstone requires real-time discussion and group chat. How does WebSocket communication work with Spring Boot and React?", "WebSockets keep a live connection open between browser and server. React sends chat messages to a Spring Boot WebSocket endpoint, and Spring broadcasts them to subscribed users in the room. REST APIs can still be used to load old messages from MySQL while WebSockets handle live updates.", "websocket", "spring-boot", "react", "chat");
            addQuestion(admin, "How can Python be used with a Java backend for AI features?", "If my main backend is Spring Boot, can I still use Python for sentiment analysis, text summarization or machine learning models?", "Yes. Spring Boot can call a Python microservice through REST APIs, or it can run rule based AI directly in Java for a smaller capstone. Python is useful for NLP libraries, model training and sentiment analysis, while Java handles authentication, database and application APIs.", "python", "ai", "java-backend", "sentiment-analysis");
        }
        if (blogs.count() == 0) {
            BlogPost one = new BlogPost();
            one.setTitle("Building Better React Forms with Validation");
            one.setSummary("A practical guide to cleaner forms, better errors, and smoother user input.");
            one.setContent("React forms become easier when each field has its own state, validation rules, and useful error messages.");
            one.setCategory("Productivity");
            one.setAuthor(admin);
            blogs.save(one);
            BlogPost two = new BlogPost();
            two.setTitle("How AI Recommendations Help Developers Find Answers Faster");
            two.setSummary("Recommendation engines can connect questions by topic, keywords, and developer intent.");
            two.setContent("DoConnect AI uses rule based NLP to predict tags and find similar questions without depending on an external paid API.");
            two.setCategory("AI/ML");
            two.setImageUrl("https://images.unsplash.com/photo-1677442136019-21780ecad995?w=900");
            two.setAuthor(admin);
            blogs.save(two);
        }
    }

    private void addQuestion(User admin, String title, String body, String aiAnswer, String... tagNames) {
        Question question = new Question();
        question.setTitle(title);
        question.setBody(body);
        question.setAuthor(admin);
        question.setScore(6);
        question.setViews(24);
        question.setSentiment("POSITIVE");
        for (String name : tagNames) {
            Tag tag = tags.findByNameIgnoreCase(name).orElseGet(() -> {
                Tag created = new Tag();
                created.setName(name);
                created.setDescription("Questions about " + name);
                return created;
            });
            tag.setUsageCount(tag.getUsageCount() + 1);
            question.getTags().add(tags.save(tag));
        }
        questions.save(question);
        Answer answer = new Answer();
        answer.setQuestion(question);
        answer.setAuthor(admin);
        answer.setBody(aiAnswer);
        answer.setScore(5);
        answer.setAccepted(true);
        answers.save(answer);
    }
}

