package com.mahmoud.videoeditor;
public class TrimRangeTest {
 static int count;
 static void valid(String s,String e,long d,long a,long b){TrimRange r=TrimRange.parse(s,e,d);if(r.startMs!=a||r.endMs!=b)throw new AssertionError();count++;}
 static void bad(String s,String e){try{TrimRange.parse(s,e,10000);}catch(IllegalArgumentException ex){count++;return;}throw new AssertionError();}
 public static void main(String[] args){valid("0","10",10000,0,10000);valid("١٫٥","٨٫٢٥",10000,1500,8250);valid("۲,۵","۳",10000,2500,3000);bad("-1","2");bad("3","3");bad("4","3");bad("0","11");bad("NaN","5");bad("0","Infinity");bad("x","5");bad("0","0.01");System.out.println(count+" validation checks passed");}
}
