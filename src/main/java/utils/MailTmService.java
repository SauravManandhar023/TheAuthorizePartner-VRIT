package utils;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.MediaType;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class MailTmService {

    private static final String API_BASE = "https://api.mail.tm";
    private static final OkHttpClient client = new OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build();
    private static final Gson gson = new Gson();

    private String emailAddress;
    private String password;
    private String token;
    private String accountId;

    public String createTempAccount() {
        try {
            String domain = getAvailableDomain();
            String timestamp = String.valueOf(System.currentTimeMillis());
            this.emailAddress = "test_" + timestamp + "@" + domain;
            this.password = "TempPass@123";

            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("address", emailAddress);
            requestBody.addProperty("password", password);

            Request request = new Request.Builder()
                .url(API_BASE + "/accounts")
                .post(RequestBody.create(
                    MediaType.parse("application/json"),
                    requestBody.toString()
                ))
                .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    System.err.println("Failed to create account. HTTP " + response.code());
                    return null;
                }

                String responseBody = response.body().string();
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                this.accountId = jsonResponse.get("id").getAsString();
                this.token = getAuthToken(this.emailAddress, this.password);

                if (this.token == null) {
                    System.err.println("Failed to obtain auth token");
                    return null;
                }

                return this.emailAddress;
            }
        } catch (Exception e) {
            System.err.println("Error creating temp email account: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private String getAvailableDomain() {
        try {
            Request request = new Request.Builder()
                .url(API_BASE + "/domains")
                .get()
                .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    System.err.println("Failed to fetch domains. HTTP " + response.code());
                    return "mail.tm";
                }

                String responseBody = response.body().string();
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                JsonArray members = jsonResponse.getAsJsonArray("hydra:member");

                for (int i = 0; i < members.size(); i++) {
                    JsonObject domainObj = members.get(i).getAsJsonObject();
                    if (domainObj.get("isActive").getAsBoolean()) {
                        return domainObj.get("domain").getAsString();
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching domains: " + e.getMessage());
        }
        return "mail.tm";
    }

    private String getAuthToken(String email, String password) {
        try {
            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("address", email);
            requestBody.addProperty("password", password);

            Request request = new Request.Builder()
                .url(API_BASE + "/token")
                .post(RequestBody.create(
                    MediaType.parse("application/json"),
                    requestBody.toString()
                ))
                .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    System.err.println("Failed to get auth token. HTTP " + response.code());
                    return null;
                }

                String responseBody = response.body().string();
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                return jsonResponse.get("token").getAsString();
            }
        } catch (Exception e) {
            System.err.println("Error getting auth token: " + e.getMessage());
            return null;
        }
    }

    public String getOTP(int timeoutSeconds) {
        if (this.token == null || this.emailAddress == null) {
            if (this.emailAddress != null && this.password != null) {
                this.token = getAuthToken(this.emailAddress, this.password);
            } else {
                throw new IllegalStateException("Account not initialized. Call createTempAccount() first.");
            }
        }

        long startTime = System.currentTimeMillis();
        long timeoutMillis = timeoutSeconds * 1000L;

        while (System.currentTimeMillis() - startTime < timeoutMillis) {
            try {
                Request request = new Request.Builder()
                    .url(API_BASE + "/messages")
                    .header("Authorization", "Bearer " + this.token)
                    .get()
                    .build();

                try (Response response = client.newCall(request).execute()) {
                    if (!response.isSuccessful()) {
                        System.err.println("Failed to fetch messages. HTTP " + response.code());
                        Thread.sleep(2000);
                        continue;
                    }

                    String responseBody = response.body().string();
                    JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                    JsonArray messages = jsonResponse.getAsJsonArray("hydra:member");

                    if (messages.size() > 0) {
                        JsonObject latestMessage = messages.get(0).getAsJsonObject();
                        String messageId = latestMessage.get("id").getAsString();

                        String messageUrl = API_BASE + "/messages/" + messageId;
                        Request msgRequest = new Request.Builder()
                            .url(messageUrl)
                            .header("Authorization", "Bearer " + this.token)
                            .get()
                            .build();

                        try (Response msgResponse = client.newCall(msgRequest).execute()) {
                            if (!msgResponse.isSuccessful()) {
                                System.err.println("Failed to fetch message content. HTTP " + msgResponse.code());
                                Thread.sleep(2000);
                                continue;
                            }

                            String msgBody = msgResponse.body().string();
                            JsonObject msgJson = gson.fromJson(msgBody, JsonObject.class);
                            String content = msgJson.get("text").getAsString();

                            Pattern pattern = Pattern.compile("\\b\\d{6}\\b");
                            Matcher matcher = pattern.matcher(content);

                            if (matcher.find()) {
                                return matcher.group();
                            }
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Error checking for OTP: " + e.getMessage());
            }

            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        throw new RuntimeException("OTP not received within " + timeoutSeconds + " seconds");
    }

    public void deleteAccount() {
        if (this.accountId == null || this.token == null) {
            return;
        }

        try {
            Request request = new Request.Builder()
                .url(API_BASE + "/accounts/" + this.accountId)
                .header("Authorization", "Bearer " + this.token)
                .delete()
                .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    System.err.println("Failed to delete account. HTTP " + response.code());
                }
            }
        } catch (Exception e) {
            System.err.println("Error deleting account: " + e.getMessage());
        } finally {
            this.emailAddress = null;
            this.password = null;
            this.token = null;
            this.accountId = null;
        }
    }

    public String getEmailAddress() {
        return this.emailAddress;
    }

    public boolean isInitialized() {
        return this.emailAddress != null && this.token != null;
    }
}
