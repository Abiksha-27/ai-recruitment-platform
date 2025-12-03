package com.recruitment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AiRecruitmentPlatformApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiRecruitmentPlatformApplication.class, args);
		System.out.println("\n" +
	            "╔══════════════════════════════════════════════════════════╗\n" +
	            "║     AI RECRUITMENT PLATFORM STARTED SUCCESSFULLY!        ║\n" +
	            "╠══════════════════════════════════════════════════════════╣\n" +
	            "║  Server URL: http://localhost:8081                      ║\n" +
	            "║  API Documentation: http://localhost:8081/swagger-ui.html║\n" +
	            "║                                                          ║\n" +
	            "║  Available Endpoints:                                    ║\n" +
	            "║  • POST   /api/auth/register                             ║\n" +
	            "║  • POST   /api/auth/login                                ║\n" +
	            "║  • GET    /api/jobs                                      ║\n" +
	            "║  • POST   /api/jobs                                      ║\n" +
	            "║  • POST   /api/candidates/process-resume                 ║\n" +
	            "║  • GET    /api/test/status                               ║\n" +
	            "║                                                          ║\n" +
	            "║  Test the API using Postman!                             ║\n" +
	            "╚══════════════════════════════════════════════════════════╝\n");
	    }
		
	}


