package application;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DPKnapsackSolver {

   
    public static class DPResult {
        public int[] dp;              
        public boolean[][] take;      
        public int W;                 
        public int n;                 
    }

    /*
     * dp[m] = max(dp[m], vj + dp[m - tj])  
     */
    public static DPResult build1D(List<Task> tasks, double maxTimeHours) {

        int W = (int) Math.round(maxTimeHours * 2.0);
        int n = tasks.size();

        int[] dp = new int[W + 1];
        boolean[][] take = new boolean[n + 1][W + 1]; 

        for (int j = 1; j <= n; j++) {

            Task t = tasks.get(j - 1);
            int tj = (int) Math.round(t.getTimeUnits() * 2.0);
            int vj = t.getValue();

            for (int m = W; m >= tj; m--) {

                int cand = vj + dp[m - tj];

                if (cand > dp[m]) {
                    dp[m] = cand;
                    take[j][m] = true; 
                }
            }
        }

        DPResult res = new DPResult();
        res.dp = dp;
        res.take = take;
        res.W = W;
        res.n = n;
        return res;
    }


    public static List<Task> getSelected(List<Task> tasks, DPResult res) {

        List<Task> sel = new ArrayList<>();
        int m = res.W;

        for (int j = res.n; j >= 1; j--) {

            if (res.take[j][m]) {
                Task t = tasks.get(j - 1);
                sel.add(t);

                int tj = (int) Math.round(t.getTimeUnits() * 2.0);
                m -= tj; 
            }
        }

        Collections.reverse(sel);
        return sel;
    }

    public static int[] getDpArray(DPResult res) {
        return res.dp;
    }

    public static int totalValue(List<Task> tasks) {
        int sum = 0;
        for (Task t : tasks) sum += t.getValue();
        return sum;
    }

    public static double totalTimeHours(List<Task> tasks) {
        double sum = 0.0;
        for (Task t : tasks) sum += t.getTimeUnits();
        return sum;
    }
}
