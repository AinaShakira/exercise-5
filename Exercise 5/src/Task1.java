import java.util.Arrays;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class Task1 extends RecursiveTask<int[]> {
    //create array, start, end, and threshold
    private int[] arr;
    private int start;
    private int end;
    private static final int THRESHOLD = 3; // Chosen THRESHOLD value

    //constructor - receive array and index positions
    public Task1(int[] arr, int start, int end) {
        this.arr = arr;
        this.start = start;
        this.end = end;
    }

    //Main task - main method for fork/join
    @Override
    protected int[] compute(){
        //if array segment size is less than or equal to the threshold
        if ((end - start) < THRESHOLD) {

            //assume first value is both min and max
            int min = arr[start];
            int max = arr[start];


            for (int i = start; i < end; i++) {
                //compare values for maximum
                if (arr[i] > max) {
                    max = arr[i];
                }

                //compare values for minimum
                if (arr[i] < min) {
                    min = arr[i];
                }
            }
                //return the minimum and maximum values for this subtask as an array
                return new int[]{min, max};
            }

            //split the array into 2 parts - find the middle positions
            int mid = start + (end - start) / 2;

            //split into left and right tasks
            Task1 left = new Task1(arr, start, mid);
            Task1 right = new Task1(arr, mid, end);

            //fork process = run left task using another thread
            left.fork();

            //compute right task in the current thread
            int[] rightResult = right.compute();

            //join result - thread will wait for left task result
            int[] leftResult = left.join();

            int finalMin = Math.min(leftResult[0], rightResult[0]);
            int finalMax = Math.max(leftResult[1], rightResult[1]);

            return new int[]{finalMin, finalMax};
    }

        // this is for main class
        public static void main(String[] args){
            //provide array
            int[] arr = new int[]{12,5,88,19,20,3,40,7,18,21,50,60};

            //create thread pool and task
            ForkJoinPool pool = new ForkJoinPool();

            //create task for the whole array
            Task1 task1 = new Task1(arr, 0, arr.length);

            //ask to execute task for the whole array
            int[] result = pool.invoke(task1);

            //print result

            System.out.println("Minimum Value: " +result[0]);
            System.out.println("Maximum Value: " +result[1]);
        }
}

