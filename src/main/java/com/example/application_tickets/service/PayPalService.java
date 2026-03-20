    package com.example.application_tickets.service;

    import org.springframework.beans.factory.annotation.Value;
    import org.springframework.http.*;
    import org.springframework.stereotype.Service;
    import org.springframework.util.LinkedMultiValueMap;
    import org.springframework.util.MultiValueMap;
    import org.springframework.web.client.RestTemplate;
    import java.util.*;

    @Service
    public class PayPalService {

        @Value("${paypal.client.id}")
        private String clientId;

        @Value("${paypal.client.secret}")
        private String clientSecret;

        private final String BASE = "https://api-m.sandbox.paypal.com";

        // 1. Получаем Access Token (нужен для авторизации каждого запроса к PayPal)
        private String getAccessToken() {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            // Используем Basic Auth (Client ID + Secret)
            headers.setBasicAuth(clientId, clientSecret);
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add("grant_type", "client_credentials");

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
            
            try {
                Map response = restTemplate.postForObject(BASE + "/v1/oauth2/token", request, Map.class);
                return (String) response.get("access_token");
            } catch (Exception e) {
                throw new RuntimeException("Failed to get PayPal Access Token: " + e.getMessage());
            }
        }

        // 2. Создаем Order и получаем ссылку для пользователя
        // Добавляем параметр paymentId, чтобы передать его в ссылки возврата
        public String createOrder(String price, Long paymentId) {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(getAccessToken());
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Формируем JSON. Важно: return_url ведет на бэкенд и несет наш ID платежа
            String jsonBody = "{" +
                "\"intent\": \"CAPTURE\"," +
                "\"purchase_units\": [{\"amount\": {\"currency_code\": \"USD\", \"value\": \"" + price + "\"}}]," +
                "\"application_context\": {" +
                    "\"return_url\": \"http://localhost:8080/api/success?paymentId=" + paymentId + "\"," +
                    "\"cancel_url\": \"http://localhost:8080/api/cancel?paymentId=" + paymentId + "\"," +
                    "\"user_action\": \"PAY_NOW\"" + // Сразу кнопка "Оплатить" в PayPal
                "}" +
            "}";

            HttpEntity<String> request = new HttpEntity<>(jsonBody, headers);
            
            try {
                Map response = restTemplate.postForObject(BASE + "/v2/checkout/orders", request, Map.class);
                List<Map<String, String>> links = (List<Map<String, String>>) response.get("links");
                
                // Ищем ссылку с rel="approve" — это и есть страница оплаты
                return links.stream()
                        .filter(l -> l.get("rel").equals("approve"))
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("No approval link found"))
                        .get("href");
            } catch (Exception e) {
                throw new RuntimeException("Failed to create PayPal Order: " + e.getMessage());
            }
        }

        // 3. Финализируем оплату (Capture)
        // Вызывается, когда юзер нажал "Оплатить" и вернулся на /api/success
        public boolean captureOrder(String orderId) {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(getAccessToken());
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> request = new HttpEntity<>("{}", headers);
            
            try {
                ResponseEntity<Map> response = restTemplate.postForEntity(
                    BASE + "/v2/checkout/orders/" + orderId + "/capture", 
                    request, 
                    Map.class
                );
                
                return "COMPLETED".equals(response.getBody().get("status"));
            } catch (Exception e) {
                System.err.println("Capture failed: " + e.getMessage());
                return false;
            }
        }
    }