package task;

public class Task {
    public static int solution(int[] my_array) {
        if  (my_array.length == 0) {
            return -1;
        }

        int min = my_array[0];
        int max = my_array[0];
        for (int i : my_array) {
            if (i < min) {
                min = i;
            }
            if (i > max) {
                max = i;
            }
        }

        if (min == max) {
            return -1;
        }


        int min1 = max;
        int min1Pos = -1;
        for (int i = 0; i < my_array.length; i++) {
            if (my_array[i] <= min1 && my_array[i] != min) {
                min1 =  my_array[i];
                min1Pos = i;
            }
        }
        return min1Pos;
    }
}
