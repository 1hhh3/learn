package org.example;

import java.io.*;
import java.util.StringTokenizer;

/**
 * 1
 * 1 2
 */
public class Main4 {
    public static void main(String[] args) throws IOException {
        BufferedReader br=new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out=new PrintWriter(new BufferedOutputStream(System.out));
        int n=Integer.parseInt(br.readLine());
        int x,st;
        StringTokenizer s;
        for(int i=0;i<n;i++){
            s=new StringTokenizer(br.readLine());
            x=Integer.parseInt(s.nextToken());
            st=Integer.parseInt(s.nextToken());
            // 可以走的总方式数量
            double sum=Math.pow(2*1.0,st);
            int ans=0;
            // 对于左边悬崖的考虑
            for(int j=1;j<=st;j++){
                if(x-j<0){
                    ans++;
                }
            }
            // 对于右边悬崖的考虑
            for(int j=1;j<=st;j++){
                if(x+j>60){
                    ans++;
                }
            }
            out.printf("%.10f",(sum-ans)/sum);
            //out.print("%.10lf",(sum-ans)*1.0/sum);
        }
        out.flush();
    }
}
