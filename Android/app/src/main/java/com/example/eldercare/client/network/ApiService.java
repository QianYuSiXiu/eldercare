package com.example.eldercare.client.network;

import com.example.eldercare.client.model.Result;
import com.example.eldercare.client.model.TokenVO;
import com.example.eldercare.client.model.UserLoginDTO;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {

    // 对应 Spring Boot 后端的 @PostMapping("/api/auth/login")
    @POST("auth/login")
    Call<Result<TokenVO>> login(@Body UserLoginDTO loginDTO);
}