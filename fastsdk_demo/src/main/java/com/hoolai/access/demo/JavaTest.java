package com.hoolai.access.demo;

import java.util.HashMap;
import java.util.Map;

public class JavaTest {

    public static void main(String[] args) {
        Map<String, String> map = new HashMap<>();
        map.put("message", "充分理解《隐私政策》");
        map.put("0", "url1");
        map.put("1", "url2");
        map.put("2", "url3");
        String str = map.get("message");
        String[] a = str.split("《");
        for(int i=0; i<a.length; i++){
            if (i > 0 && i < a.length){
                String url = map.get(String.valueOf(i - 1));
                String str1 = a[i].split("》")[0];
                System.out.println("名称：" + str.substring(str.indexOf(str1) - 1, str.indexOf(str1)+str1.length()+1) + ", 链接:" + url);
            }
        }
//        for (String c:a){
//            System.out.println("数组a：" + c);
//        }
//        for (String c:b){
//            System.out.println("数组b:" + c);
//        }
//        System.out.println(str.substring(str.indexOf("《"), str.indexOf("》") + 1));
//        System.out.println(str.substring(str.lastIndexOf("《"), str.lastIndexOf("》") + 1));
//        System.out.println(str.substring(a[1].length(), b[1].length() + 1));

//        System.out.println(b.length);
    }
}
