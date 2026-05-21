import java.util.Arrays;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.ForkJoinPool;

public class Task2  extends RecursiveTask<int[]> {

    private int[] scores;
    private int start;
    private int end;
    private static final int THRESHOLD = 5;

    public Task2(int[] scores, int start, int end) {
        this.scores = scores;
        this.start = start;
        this.end = end;
    }

    //Main task - main method for fork/join
    @Override
    protected int[] compute() {
        if  (end - start < THRESHOLD) {
            int[] taskcount = new int [5];

            for (int i = start; i < end; i++) {
                if (scores[i] >= 85 && scores[i] <= 100){
                    taskcount[0]++; //A
                }else if (scores[i] >= 70 && scores[i] <= 84){
                    taskcount[1]++; //B
                }else if  (scores[i] >= 55 && scores[i] <= 69){
                    taskcount[2]++; //C
                }else if (scores[i] >= 40 && scores[i] <= 54){
                    taskcount[3]++; //D
                }else if (scores[i] >= 0 && scores[i] <= 39){
                    taskcount[4]++; //F
                }
            }

            //return the computed counts for this subject
            return taskcount;
        }

        //split array to 2 parts
        int mid = start + (end - start) / 2;

        Task2 left  = new Task2(scores, start, mid);
        Task2 right = new Task2(scores, mid, end);

        left.fork();

        int[] righResult = right.compute();

        int[] leftResult = left.join();

        int[] finalResult = new int[5];
        for (int i = 0; i < 5; i++) {
            finalResult[i] = leftResult[i] + righResult[i];
        }

        return finalResult;
    }

    //Main class
    public static void main(String[] args) {

        int[] score = {75, 88, 92, 55, 63, 79, 100, 82, 45, 38, 67, 73, 89, 95, 50};

        ForkJoinPool pool = new ForkJoinPool();

        Task2 task = new Task2(score, 0, score.length);

        int[] result = pool.invoke(task);

        System.out.println("--- Final Grade Counts---");
        System.out.println("Grade A (85-100): " + result[0]);
        System.out.println("Grade B (75-84): " + result[1]);
        System.out.println("Grade C (55-69): " + result[2]);
        System.out.println("Grade D (40-54): " + result[3]);
        System.out.println("Grade E (0-39): " + result[4]);
    }
}


