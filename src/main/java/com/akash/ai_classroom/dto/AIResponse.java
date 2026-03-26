package com.akash.ai_classroom.dto;

public class AIResponse {

    private String answer;
    private String fileName;
    private Integer page;
    private String context;

    public String getContext() {
		return context;
	}

	public void setContext(String context) {
		this.context = context;
	}

	public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }
}