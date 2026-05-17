package org.example;

import java.io.*;
import java.util.StringTokenizer;

/**
 * 1
 * 4
 * 6 2 3 1
 */
public class Main2 {
    public static void main(String[] args) throws IOException {
        BufferedReader br=new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out=new PrintWriter(new BufferedOutputStream(System.out));
        StringTokenizer st;
        int n=Integer.parseInt(br.readLine());
        for(int i=0;i<n;i++){
            int t=Integer.parseInt(br.readLine());
            int[]nums=new int[t];
            st=new StringTokenizer(br.readLine());
            for(int j=0;j<t;j++){
                nums[j] = Integer.parseInt(st.nextToken());
            }
            // 计算出最大的最小公倍数
            long max=1L;
            for(int j=0;j<t;j++){
                max=LCM(max,nums[j]);
            }

            int ans=Integer.MAX_VALUE;

            // 枚举左端点
            for(int l=0;l<t;l++) {
                long cur = nums[l];
                for (int r = l; r < t; r++) {
                    cur = LCM(cur, nums[r]);
                    if (cur == max) {
                        ans = Math.min(ans, r - l +1 );
                        break;// 当前左端点开始找到最小的长度
                    }
                }
            }
            out.println(ans);

        }

        out.flush();
    }
    private static long GCD(long a,long b){
        while(b!=0){
            long temp=b;
            b=a%b;
            a=temp;
        }
        return a;
    }
    private static long LCM(long a,long b){
        return a*b/GCD(a,b);
    }
    private static long LCM2(long a,long b){
        long max=Math.max(a,b);
        for(long x=max;x<Long.MAX_VALUE;x++){
            if(x%a==0&&x%b==0){
                return x;
            }
        }
        return -1;
    }
}
