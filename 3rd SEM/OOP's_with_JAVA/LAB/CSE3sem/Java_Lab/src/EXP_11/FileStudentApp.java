package EXP_11;

import java.io.*;
import java.util.*;

public class FileStudentApp {
	public static void main(String[]args) {
		String file = "students.txt";
		
		try {
			//program to add students 
		BufferedWriter bw = new BufferedWriter(new FileWriter(file));
		
		bw.write("Arfat,1ms405,99"); bw.newLine();
		bw.write("Nancy,1ms406,77");bw.newLine();
		bw.write("sam,1ms407,88"); bw.newLine();
		bw.write("raj,1ms408,23"); bw.newLine();
		bw.write("danish,1ms409,88"); bw.newLine();
		bw.close();
		
		//diplay the details of the students
		
		BufferedReader br = new BufferedReader(new FileReader(file));
		String line;
		
		System.out.println("The Student details are \nName\tusn\tmarks");
		while((line =br.readLine()) != null) {
			String[] p=line.split(",");
			System.out.println(p[1]+"\t"+p[0]+"\t"+p[2]);
		}
		br.close();
		
		//find the specific usn 
		br = new BufferedReader(new FileReader(file));
		boolean found =false;
		
		Scanner sc = new Scanner(System.in);
		System.out.println("ENter the usn to find:");
		String usn = sc.nextLine();
		while((line =br.readLine())!=null) {
		String[] p=line.split(",");
			if (p[1].equals(usn)) {
				System.out.println("The Strudent with usn :"+ usn+" is found");
				System.out.println("Name :"+p[0]);
				System.out.println("usn  :"+p[1]);
				System.out.println("Marks:"+p[2]);
				found = true;
			}
		}
		br.close();
		sc.close();
		if(!found) {
			System.out.println("The student with given usn is not found");
		}
		}catch(IOException e) {
			System.out.println("ERROR = "+e.getMessage());
		}
	}
} 