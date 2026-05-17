package org.example;

import java.io.*;
import java.util.StringTokenizer;

public class Main6 {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(new BufferedOutputStream(System.out));
        StringTokenizer st;
        int t = Integer.parseInt(br.readLine());
        int n, x;
        for (int i = 0; i < t; i++) {
            int ouHe = 0;
            int jiHe = 0;
            int jiOuHe = 0;
            st = new StringTokenizer(br.readLine());
            n = Integer.parseInt(st.nextToken());
            x = Integer.parseInt(st.nextToken());
            int k = 0;

            int j=2;
            st = new StringTokenizer(br.readLine());
            while(j<n) {
                int ou = 0;
                int ji = 0;
                while (k++ < 2) {
                    int num = Integer.parseInt(st.nextToken());
                    if (num % 2 == 0) {
                        ou++;
                    } else {
                        ji++;
                    }
                }
                if (ji == 0) {
                    ouHe++;
                } else if (ou == 0) {
                    jiHe++;
                } else {
                    jiOuHe++;
                }
                k = 0;
                j+=2;
            }
            if(n%2!=0) {
                // 最后一个数字
                int num = Integer.parseInt(st.nextToken());
                if (num % 2 == 0) {
                    ouHe++;
                } else {
                    jiHe++;
                }
            }
            if (jiOuHe >= x) {
                out.println("Yes");
            } else {
                int left=x-jiOuHe;
                if (jiHe % 2 != 0||(left%2!=0&&jiHe>0)) {
                    out.println("Yes");
                } else {
                    out.println("No");
                }
            }
        }
        out.flush();
    }
}
