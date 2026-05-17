package org.example;
import java.io.*;
import java.util.*;

/**
 * 1
 * 5
 */
public class Main3 {
    private static Map<Integer,Boolean>cache=new HashMap<>();
    public static void main(String[] args) throws IOException {
        BufferedReader br=new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out=new PrintWriter(new BufferedOutputStream(System.out));

       int n=Integer.parseInt(br.readLine());
       for(int i=0;i<n;i++){
           int x=Integer.parseInt(br.readLine());
           boolean flag=false;
           if(isSu(x)){
               for(int j=2;j<=x/2;j++){
                    if((isSu(j)&&isSu(x-j))){
                        out.println("Yes");
                        flag=true;
                        break;
                    }
               }
           }
           if(!flag){
               out.println("No");
           }

       }
        out.flush();
    }
    private static boolean isSu(int num){
        if(num==1){
            return false;
        }
        if(cache.containsKey(num)){
            return cache.get(num);
        }
        for(int i=2;i*i<num;i++){
            if(num%i==0){
                cache.put(num,false);
                return false;
            }
        }
        cache.put(num,true);
        return true;
    }
}