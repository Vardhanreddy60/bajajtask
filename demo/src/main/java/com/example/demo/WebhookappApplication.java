package com.example.demo;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication
public class WebhookappApplication {

	public static void main(String[] args) {
		SpringApplication.run(WebhookappApplication.class, args);
	}

	@Bean
	WebClient webClient(WebClient.Builder builder) {
		return builder.build();
	}

	@Bean
	ApplicationRunner runner(WebClient webClient) {
		return args -> {
			// Step 1: Prepare the POST body
			var requestBody = new GenerateWebhookRequest(
					"Vardhan S",
					"U25UV22T043113",
					"vardhan.s@campusuvce.in"
			);

			String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

			// Step 2: Generate webhook and get response
			GenerateWebhookResponse resp = webClient.post()
					.uri(generateUrl)
					.bodyValue(requestBody)
					.retrieve()
					.bodyToMono(GenerateWebhookResponse.class)
					.block();

			if (resp == null) {
				System.err.println("❌ Failed to generate webhook!");
				return;
			}

			System.out.println("\n✅ Webhook generated successfully!");
			System.out.println("Webhook URL   : " + resp.getWebhook());
			System.out.println("Access Token  : " + resp.getAccessToken());

			// Step 3: Add your solved SQL query here 👇
			String finalSql = """
					WITH ranked_payments AS (
					    SELECT\s
					        p.PAYMENT_ID,
					        p.EMP_ID,
					        p.AMOUNT,
					        RANK() OVER (ORDER BY p.AMOUNT DESC) AS rnk
					    FROM PAYMENTS p
					    WHERE DAY(p.PAYMENT_TIME) <> 1
					)
					SELECT\s
					    rp.AMOUNT AS SALARY,
					    CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,
					    TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE,
					    d.DEPARTMENT_NAME
					FROM ranked_payments rp
					JOIN EMPLOYEE e ON rp.EMP_ID = e.EMP_ID
					JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
					WHERE rp.rnk = 1;
					
            """;

			var submitBody = new SubmitRequest(finalSql);

			String webhookUrl = resp.getWebhook();
			String accessToken = resp.getAccessToken();

			// Step 4: Submit your query to the webhook
			String submitResponse = webClient.post()
					.uri(webhookUrl)
					.header("Authorization", accessToken) // ✅ No "Bearer" needed for this API
					.bodyValue(submitBody)
					.retrieve()
					.bodyToMono(String.class)
					.block();

			System.out.println("\n📨 Submission response:");
			System.out.println(submitResponse);
		};
	}

	// Request DTO
	public record GenerateWebhookRequest(String name, String regNo, String email) {}

	// Response DTO
	public static class GenerateWebhookResponse {
		private String webhook;
		private String accessToken;
		private String question;
		private String questionUrl;

		public String getWebhook() { return webhook; }
		public void setWebhook(String webhook) { this.webhook = webhook; }

		public String getAccessToken() { return accessToken; }
		public void setAccessToken(String accessToken) { this.accessToken = accessToken; }

		public String getQuestion() { return question; }
		public void setQuestion(String question) { this.question = question; }

		public String getQuestionUrl() { return questionUrl; }
		public void setQuestionUrl(String questionUrl) { this.questionUrl = questionUrl; }
	}

	// Submit request DTO
	public record SubmitRequest(String finalQuery) {}
}
