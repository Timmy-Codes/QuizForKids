package com.timmycodes.quizforkids;

import java.util.ArrayList;
import java.util.Random;

public class Question {

    private String question;
    private int imageRes;
    private String solution;



    private String option1;
    private String option2;
    private String option3;

    //constructor for text based answers
    public Question(String question, int imageRes, String solution)
    {
        this.question = question;
        this.imageRes = imageRes;
        this.solution = solution;
    }

    //constructor for multiple choice based questions
    public Question(String question, int imageRes, String option1, String option2, String option3, String solution)
    {
        this.question = question;
        this.imageRes = imageRes;
        this.solution = solution;
        this.option1 = option1;
        this.option2 = option2;
        this.option3 = option3;
    }

    //class method that returns string array of random question numbers
    static String [] genQuestionNums()
    {
        String [] qNumArray = new String[4];
        ArrayList<Integer> qSet = new ArrayList<>();

        Random rand = new Random();
        int count = 0;

        //generate random numbers and add to array list
        while(count < 4)
        {
            int qNum = rand.nextInt(10) + 1;
            if(!qSet.contains(qNum))
            {
                qSet.add(qNum);
                count++;
            }
        }

        //convert integer array list to string array
        for (int i=0; i < 4; i++)
        {
            qNumArray[i] = qSet.get(i).toString();
        }

        return qNumArray;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public int getImageRes() {
        return imageRes;
    }

    public void setImageRes(int imageRes) {
        this.imageRes = imageRes;
    }

    public String getSolution() {
        return solution;
    }

    public void setSolution(String solution) {
        this.solution = solution;
    }

    public String getOption1() {
        return option1;
    }

    public void setOption1(String option1) {
        this.option1 = option1;
    }

    public String getOption2() {
        return option2;
    }

    public void setOption2(String option2) {
        this.option2 = option2;
    }

    public String getOption3() {
        return option3;
    }

    public void setOption3(String option3) {
        this.option3 = option3;
    }
}
