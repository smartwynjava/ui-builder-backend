package com.uibuilder.util;

import java.util.ArrayList;
import java.util.List;

public class FunctionSeprator {

	public static String seprate() {
		return null;

	}

	public static void main(String[] args) {

		String str = "Func1() {alsmglsdkmlbmdgbsd} Func2(x,y,z) {return y;} Func3(x:int, y:Boolean){}  ";
		StringBuilder sb = new StringBuilder(str); 
		System.out.println("original string: " + sb);
		int start = 0;
		int end = 0;
		int minus = 0;
		
		List<String>sepratedFunctions=new ArrayList<>();
		for (int i = 0; i < str.length(); i++) {

			if (str.charAt(i) == '{') {
				System.out.println(">>>index {=" + i);
				start = i;
			}
			if (str.charAt(i) == '}') {
				System.out.println("index }=" + i+"<<<");
				end = i;
			}
			if (start != 0 && end != 0) {
				sb.replace(start - minus, end - minus + 1, "@");
				minus += end - start;
				start = 0;
				end = 0;
			}
		}
		System.out.println(sb);
		String string = sb.toString();
		String[] split = string.split("@");
		System.out.println("\n"+split[0]+"\n"+split[1]+"\n"+split[2]);
		
		for(int j=0;j<split.length-1;j++)
		{
			String functioSignature=split[j];
			
			System.out.println(functioSignature+"5555555");
			for(int k=0;k<functioSignature.length();k++)
			{
				if(functioSignature.charAt(k)=='(')
				{
					sepratedFunctions.add(functioSignature.substring(0, k));
				}
			}
		}
		
		System.out.println(">>>>>>>"+sepratedFunctions);

	}
}
