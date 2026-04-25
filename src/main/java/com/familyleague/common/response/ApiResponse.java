package com.familyleague.common.response;

public class ApiResponse<T> {

	private boolean success;
	private String message;
	private T data;

	private ApiResponse(boolean success, String message, T data) {
		this.success = success;
		this.message = message;
		this.data = data;
	}

	public static <T> ApiResponse<T> ok(String message, T data) {
		return new ApiResponse<>(true, message, data);
	}

	public static <T> ApiResponse<T> ok(T data) {
		return new ApiResponse<>(true, "Success", data);
	}

	public boolean isSuccess() { return success; }
	public String getMessage() { return message; }
	public T getData() { return data; }
}
