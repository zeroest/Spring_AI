package me.zeroest.spring_ai.ch3.service;

import me.zeroest.spring_ai.ch3.model.Answer;
import me.zeroest.spring_ai.ch3.model.Question;

public interface LlmService {

    Answer getAnswer(Question question);

}
