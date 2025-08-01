import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class PolynomialSecretFinder {

    static class Point {
        int x;
        long y;

        Point(int x, long y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) {
        try {
            JSONParser parser = new JSONParser();
            JSONObject obj = (JSONObject) parser.parse(new FileReader("test.json"));

            JSONObject keys = (JSONObject) obj.get("keys");
            int n = Integer.parseInt(keys.get("n").toString());
            int k = Integer.parseInt(keys.get("k").toString());
            int degree = k - 1;

            List<Point> points = new ArrayList<>();

            for (int i = 1; i <= n && points.size() < k; i++) {
                String key = String.valueOf(i);
                if (!obj.containsKey(key)) continue;

                JSONObject pointObj = (JSONObject) obj.get(key);
                String baseStr = pointObj.get("base").toString();
                String valueStr = pointObj.get("value").toString();
                int base = Integer.parseInt(baseStr);

                try {
                    long decodedY = new BigInteger(valueStr, base).longValue();
                    points.add(new Point(i, decodedY));
                } catch (Exception e) {
                    System.out.println("Error decoding value at key " + i);
                }
            }

            if (points.size() < k) {
                System.out.println("Insufficient valid points to solve.");
                return;
            }

            double[][] A = new double[k][k];
            double[] b = new double[k];

            for (int i = 0; i < k; i++) {
                int x = points.get(i).x;
                long y = points.get(i).y;
                for (int j = 0; j < k; j++) {
                    A[i][j] = Math.pow(x, degree - j);
                }
                b[i] = y;
            }

            double[] coeffs = gaussianElimination(A, b);
            double c = coeffs[k - 1];
            System.out.printf("The value of c (constant term) is: %.0f\n", c);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static double[] gaussianElimination(double[][] A, double[] b) {
        int n = A.length;
        for (int i = 0; i < n; i++) {
            int maxRow = i;
            for (int k = i + 1; k < n; k++) {
                if (Math.abs(A[k][i]) > Math.abs(A[maxRow][i])) {
                    maxRow = k;
                }
            }

            double[] tempA = A[i];
            A[i] = A[maxRow];
            A[maxRow] = tempA;

            double tempB = b[i];
            b[i] = b[maxRow];
            b[maxRow] = tempB;

            for (int k = i + 1; k < n; k++) {
                double factor = A[k][i] / A[i][i];
                for (int j = i; j < n; j++) {
                    A[k][j] -= factor * A[i][j];
                }
                b[k] -= factor * b[i];
            }
        }

        double[] x = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            x[i] = b[i];
            for (int j = i + 1; j < n; j++) {
                x[i] -= A[i][j] * x[j];
            }
            x[i] /= A[i][i];
        }
        return x;
    }
}
