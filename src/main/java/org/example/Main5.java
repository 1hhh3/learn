package org.example;
/**
 * 4 5
 * 1 2 3 4
 * 1 3
 * 2 2
 * 3 1
 * 4 1
 * 3 2
 */

import java.io.*;
import java.util.StringTokenizer;

public class Main5 {
    public static void main(String[]args)throws IOException {
        BufferedReader br=new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out=new PrintWriter(new BufferedOutputStream(System.out));
        int n,q;
        StringTokenizer st=new StringTokenizer(br.readLine());
        n=Integer.parseInt(st.nextToken());
        q=Integer.parseInt(st.nextToken());
        int[]nums=new int[n+1];
        st=new StringTokenizer(br.readLine());
        for(int i=1;i<=n;i++){
            nums[i]=Integer.parseInt(st.nextToken());
        }
        for(int i=0;i<q;i++){
            st=new StringTokenizer(br.readLine());
            int x=Integer.parseInt(st.nextToken());
            int k=Integer.parseInt(st.nextToken());
            int j=x+k-1;
            nums[0]=nums[j];
            nums[j]=nums[x];
            if(x==j){
                continue;
            }
            for(int g=x+1;g<j;g++){
                nums[g-1]=nums[g];
            }
            nums[j-1]=nums[0];
        }
        for(int i=1;i<n;i++){
            out.print(nums[i]+" ");
        }
        out.print(nums[n]);
        out.flush();
    }
    private static void swap(int[]nums,int i,int j){
        int tmp=nums[i];
        nums[i]=nums[j];
        nums[j]=tmp;
    }
    private static void reverse(int[]nums,int i,int j){
        while(i<j){
            swap(nums,i++,j--);
        }
    }
}
