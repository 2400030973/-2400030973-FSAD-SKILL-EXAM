package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class ClientDemo {

    private static SessionFactory sessionFactory;

    public static void main(String[] args) {
        // Initialize Hibernate before starting the Spring application
        try {
            Configuration configuration = new Configuration();
            configuration.configure("hibernate.cfg.xml");
            sessionFactory = configuration.buildSessionFactory();
        } catch (Exception ex) {
            System.err.println("Initial SessionFactory creation failed." + ex);
            throw new ExceptionInInitializerError(ex);
        }

        // Start the Spring Boot Web Server
        SpringApplication.run(ClientDemo.class, args);
    }

    @GetMapping("/")
    public String runHqlOperations() {
        StringBuilder result = new StringBuilder();
        result.append("<html><head><title>HQL Operations Demo</title>");
        result.append("<style>");
        result.append("body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f4f7f6; padding: 40px; color: #333; }");
        result.append(".container { background-color: white; padding: 30px; border-radius: 8px; box-shadow: 0 4px 6px rgba(0,0,0,0.1); max-width: 600px; margin: 0 auto; }");
        result.append("h2 { color: #2c3e50; }");
        result.append(".success { color: #27ae60; font-weight: bold; }");
        result.append(".info { color: #2980b9; }");
        result.append(".error { color: #c0392b; font-weight: bold; }");
        result.append("</style></head><body>");
        
        result.append("<div class='container'>");
        result.append("<h2>HQL Operations Execution</h2>");

        if (sessionFactory == null) {
            result.append("<p class='error'>SessionFactory is not initialized. Please check backend logs.</p></div></body></html>");
            return result.toString();
        }

        Session session = sessionFactory.openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            // 1. Insert records using a persistent object.
            Ticket ticket1 = new Ticket(1, "John Doe", "2023-10-25", "Booked");
            session.save(ticket1);
            
            Ticket ticket2 = new Ticket(2, "Jane Smith", "2023-11-01", "Pending");
            session.save(ticket2);
            
            result.append("<p class='success'>✔ Tickets inserted successfully (IDs 1 and 2).</p>");

            // Flush and clear session so subsequent update HQL hits DB and we don't rely on cache
            session.flush();
            session.clear();

            // 2. Update the name and status fields based on the id using HQL with positional parameters
            String hqlUpdate = "update Ticket set name = ?1, status = ?2 where id = ?3";
            Query query = session.createQuery(hqlUpdate);
            query.setParameter(1, "John Updated");
            query.setParameter(2, "Confirmed");
            query.setParameter(3, 1);
            
            int updatedRows = query.executeUpdate();
            result.append("<p class='info'>➜ Rows updated using HQL positional parameters: ").append(updatedRows).append("</p>");

            transaction.commit();
            result.append("<p class='success'>✔ Transaction committed successfully.</p>");
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            result.append("<p class='error'>✘ Error executing operations: ").append(e.getMessage()).append("</p>");
            e.printStackTrace();
        } finally {
            session.close();
        }

        result.append("</div></body></html>");
        return result.toString();
    }
}
