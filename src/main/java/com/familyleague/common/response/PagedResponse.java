package com.familyleague.common.response;

import java.util.List;

import org.springframework.data.domain.Page;

public class PagedResponse<T> {

	private List<T> content;
	private int page;
	private int size;
	private long totalElements;
	private int totalPages;

	public PagedResponse(Page<T> pageResult) {
		this.content = pageResult.getContent();
		this.page = pageResult.getNumber();
		this.size = pageResult.getSize();
		this.totalElements = pageResult.getTotalElements();
		this.totalPages = pageResult.getTotalPages();
	}

	public static <T> PagedResponse<T> of(Page<T> pageResult) {
		return new PagedResponse<>(pageResult);
	}

	public List<T> getContent() { return content; }
	public int getPage() { return page; }
	public int getSize() { return size; }
	public long getTotalElements() { return totalElements; }
	public int getTotalPages() { return totalPages; }
}
