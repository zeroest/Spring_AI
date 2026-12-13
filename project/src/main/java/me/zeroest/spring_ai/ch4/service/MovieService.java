package me.zeroest.spring_ai.ch4.service;


import me.zeroest.spring_ai.ch4.model.Movie;
import me.zeroest.spring_ai.ch4.model.ReviewAnalysis;

import java.util.List;

public interface MovieService {

    Movie findMovie(String title);

    List<Movie> findMoviesByDirector(String director, int count);

    String askRawJsonTrap(String title);

    String askRawJsonFixed(String title);

    String describeFormatMovie();

    String describeFormatReviewAnalysis();

    ReviewAnalysis analyzeReviewWithLlm(String review);

    ReviewAnalysis analyzeReviewWithJev(String review);

}