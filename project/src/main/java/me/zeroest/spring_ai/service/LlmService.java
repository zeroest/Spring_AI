package me.zeroest.spring_ai.service;

import me.zeroest.spring_ai.model.Answer;
import me.zeroest.spring_ai.model.Question;

public interface LlmService {

    Answer getAnswer(Question question);

}
