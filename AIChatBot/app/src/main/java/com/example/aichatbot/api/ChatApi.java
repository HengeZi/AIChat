package com.example.aichatbot.api;

import java.util.Map;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

public class ChatRequest {
    private String message;
    private String userId;

    public ChatRequest(String message, String userId) {
        this.message = message;
        this.userId = userId;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}

class ChatResponse {
    private String reply;
    private boolean success;
    private String errorMessage;

    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}

public interface ChatApi {
    @POST("chat")
    Call<ChatResponse> sendMessage(@Body ChatRequest request);

    @GET("https://api.openai.com/v1/chat/completions")
    @retrofit2.http.Headers("Content-Type: application/json")
    Call<Map<String, Object>> sendToOpenAI(
            @Header("Authorization") String token,
            @Body Map<String, Object> requestBody
    );
}
